package com.gestobra.reports.service;

import com.gestobra.costs.dto.ProjectCostSummaryResponse;
import com.gestobra.costs.service.ProjectCostService;
import com.gestobra.dailylogs.entity.DailyLog;
import com.gestobra.dailylogs.repository.DailyLogRepository;
import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.repository.MaterialRepository;
import com.gestobra.progress.entity.ProgressReport;
import com.gestobra.progress.repository.ProgressReportRepository;
import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.reports.dto.*;
import com.gestobra.reports.enums.ReportExportStatus;
import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import com.gestobra.tasks.mapper.TaskMapper;
import com.gestobra.tasks.repository.TaskRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReportsService {

    private final ProjectRepository projectRepository;
    private final ProjectCostService projectCostService;
    private final ProgressReportRepository progressReportRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProjectWorkerRepository projectWorkerRepository;
    private final TaskRepository taskRepository;
    private final DailyLogRepository dailyLogRepository;
    private final MaterialRepository materialRepository;

    public ReportsService(ProjectRepository projectRepository,
                          ProjectCostService projectCostService,
                          ProgressReportRepository progressReportRepository,
                          InventoryMovementRepository inventoryMovementRepository,
                          PurchaseRepository purchaseRepository,
                          ProjectWorkerRepository projectWorkerRepository,
                          TaskRepository taskRepository,
                          DailyLogRepository dailyLogRepository,
                          MaterialRepository materialRepository) {
        this.projectRepository = projectRepository;
        this.projectCostService = projectCostService;
        this.progressReportRepository = progressReportRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.purchaseRepository = purchaseRepository;
        this.projectWorkerRepository = projectWorkerRepository;
        this.taskRepository = taskRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.materialRepository = materialRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectProgressReportResponse> projectProgress(ReportFilterRequest filter) {
        List<Project> projects = projects(filter);
        return projects.stream()
                .map(project -> {
                    List<ProgressReport> reports = progressReportRepository
                            .search(null, project.getId(), null, filter.dateFrom(), filter.dateTo(), null, Pageable.unpaged())
                            .getContent();
                    LocalDate latest = reports.stream().map(ProgressReport::getReportDate).max(LocalDate::compareTo).orElse(null);
                    return new ProjectProgressReportResponse(
                            project.getId(),
                            project.getCode(),
                            project.getName(),
                            project.getClient().getName(),
                            project.getStatus(),
                            project.getProgressPercentage(),
                            reports.size(),
                            latest
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectCostsReportResponse> projectCosts(ReportFilterRequest filter) {
        return projects(filter).stream()
                .map(projectCostService::buildSummary)
                .map(this::toProjectCostsReport)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialUsageReportResponse> materialUsage(ReportFilterRequest filter) {
        List<InventoryMovement> movements = inventoryMovementRepository
                .search(null, filter.materialId(), filter.projectId(), null, InventoryMovementType.OUT, filter.dateFrom(), filter.dateTo(), Pageable.unpaged())
                .getContent();
        List<InventoryMovement> losses = inventoryMovementRepository
                .search(null, filter.materialId(), filter.projectId(), null, InventoryMovementType.LOSS, filter.dateFrom(), filter.dateTo(), Pageable.unpaged())
                .getContent();
        return java.util.stream.Stream.concat(movements.stream(), losses.stream())
                .filter(movement -> matchesCategory(movement.getMaterial(), filter.category()))
                .collect(Collectors.groupingBy(this::materialUsageKey))
                .values()
                .stream()
                .map(this::toMaterialUsage)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PurchasesReportResponse> purchases(ReportFilterRequest filter) {
        PurchaseStatus status = parseEnum(PurchaseStatus.class, filter.status());
        return purchaseRepository.search(null, status, filter.supplierId(), filter.projectId(), filter.dateFrom(), filter.dateTo(), Pageable.unpaged())
                .getContent()
                .stream()
                .map(this::toPurchasesReport)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectWorkersReportResponse> projectWorkers(ReportFilterRequest filter) {
        AssignmentStatus status = parseEnum(AssignmentStatus.class, filter.status());
        return projectWorkerRepository.search(status, filter.workerId(), filter.projectId(), Pageable.unpaged())
                .getContent()
                .stream()
                .filter(assignment -> withinAssignmentDates(assignment, filter.dateFrom(), filter.dateTo()))
                .map(this::toProjectWorkersReport)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PendingTasksReportResponse> pendingTasks(ReportFilterRequest filter) {
        TaskStatus status = parseEnum(TaskStatus.class, filter.status());
        TaskPriority priority = parseEnum(TaskPriority.class, filter.priority());
        return taskRepository.search(null, filter.projectId(), status, priority, null, null, null, filter.dateFrom(), filter.dateTo(), Pageable.unpaged())
                .getContent()
                .stream()
                .filter(task -> task.getStatus() != TaskStatus.DONE && task.getStatus() != TaskStatus.CANCELLED)
                .map(this::toPendingTasksReport)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DailyLogsReportResponse> dailyLogs(ReportFilterRequest filter) {
        return dailyLogRepository.search(null, filter.projectId(), null, filter.dateFrom(), filter.dateTo(), null, Pageable.unpaged())
                .getContent()
                .stream()
                .map(this::toDailyLogsReport)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InventoryStockReportResponse> inventoryStock(ReportFilterRequest filter) {
        MaterialStatus status = parseEnum(MaterialStatus.class, filter.status());
        List<Material> materials = filter.materialId() == null
                ? materialRepository.search(null, status, filter.category(), null, null, Pageable.unpaged()).getContent()
                : materialRepository.findById(filter.materialId()).map(List::of).orElse(List.of());
        return materials.stream()
                .filter(material -> status == null || material.getStatus() == status)
                .filter(material -> matchesCategory(material, filter.category()))
                .map(this::toInventoryStockReport)
                .toList();
    }

    public ReportExportResponse export(ReportExportRequest request) {
        return new ReportExportResponse(
                request.reportType(),
                request.format(),
                ReportExportStatus.PREPARED,
                "Export generation is prepared but not enabled in this version.",
                null,
                LocalDateTime.now()
        );
    }

    private List<Project> projects(ReportFilterRequest filter) {
        if (filter.projectId() != null) {
            return projectRepository.findById(filter.projectId()).map(List::of).orElse(List.of());
        }
        ProjectStatus status = parseEnum(ProjectStatus.class, filter.status());
        return projectRepository.search(null, status, null, filter.clientId(), null, filter.dateFrom(), filter.dateTo(), Pageable.unpaged())
                .getContent();
    }

    private ProjectCostsReportResponse toProjectCostsReport(ProjectCostSummaryResponse summary) {
        return new ProjectCostsReportResponse(
                summary.projectId(),
                summary.projectCode(),
                summary.projectName(),
                summary.estimatedBudget(),
                summary.purchaseCost(),
                summary.inventoryCost(),
                summary.laborCost(),
                summary.additionalExpenses(),
                summary.actualCost(),
                summary.remainingBudget(),
                summary.budgetUsagePercentage(),
                summary.isOverBudget()
        );
    }

    private String materialUsageKey(InventoryMovement movement) {
        UUID projectId = movement.getProject() == null ? new UUID(0L, 0L) : movement.getProject().getId();
        return movement.getMaterial().getId() + "::" + projectId;
    }

    private MaterialUsageReportResponse toMaterialUsage(List<InventoryMovement> movements) {
        InventoryMovement first = movements.get(0);
        BigDecimal quantity = movements.stream().map(InventoryMovement::getQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCost = movements.stream().map(InventoryMovement::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new MaterialUsageReportResponse(
                first.getMaterial().getId(),
                first.getMaterial().getSku(),
                first.getMaterial().getName(),
                first.getProject() == null ? null : first.getProject().getId(),
                first.getProject() == null ? "Unassigned" : first.getProject().getName(),
                quantity,
                totalCost
        );
    }

    private PurchasesReportResponse toPurchasesReport(Purchase purchase) {
        return new PurchasesReportResponse(
                purchase.getId(),
                purchase.getPurchaseNumber(),
                purchase.getPurchaseDate(),
                purchase.getStatus(),
                purchase.getSupplier().getName(),
                purchase.getProject() == null ? null : purchase.getProject().getId(),
                purchase.getProject() == null ? "Unassigned" : purchase.getProject().getName(),
                purchase.getTotal()
        );
    }

    private ProjectWorkersReportResponse toProjectWorkersReport(ProjectWorker assignment) {
        return new ProjectWorkersReportResponse(
                assignment.getId(),
                assignment.getProject().getId(),
                assignment.getProject().getCode(),
                assignment.getProject().getName(),
                assignment.getWorker().getId(),
                assignment.getWorker().getFirstName() + " " + assignment.getWorker().getLastName(),
                assignment.getRoleOnProject(),
                assignment.getStartDate(),
                assignment.getEndDate(),
                assignment.getStatus(),
                assignment.getAgreedDailyRate(),
                estimatedLaborCost(assignment)
        );
    }

    private PendingTasksReportResponse toPendingTasksReport(Task task) {
        return new PendingTasksReportResponse(
                task.getId(),
                task.getProject().getId(),
                task.getProject().getCode(),
                task.getProject().getName(),
                task.getTitle(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.isCritical(),
                TaskMapper.isOverdue(task)
        );
    }

    private DailyLogsReportResponse toDailyLogsReport(DailyLog log) {
        return new DailyLogsReportResponse(
                log.getId(),
                log.getProject().getId(),
                log.getProject().getCode(),
                log.getProject().getName(),
                log.getLogDate(),
                log.getWeather(),
                log.getSummary(),
                log.getWorkerCount()
        );
    }

    private InventoryStockReportResponse toInventoryStockReport(Material material) {
        return new InventoryStockReportResponse(
                material.getId(),
                material.getSku(),
                material.getName(),
                material.getCategory(),
                material.getCurrentStock(),
                material.getMinimumStock(),
                material.getReferenceCost(),
                material.getCurrentStock().multiply(material.getReferenceCost()),
                stockStatus(material)
        );
    }

    private boolean withinAssignmentDates(ProjectWorker assignment, LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom != null && assignment.getEndDate() != null && assignment.getEndDate().isBefore(dateFrom)) {
            return false;
        }
        return dateTo == null || !assignment.getStartDate().isAfter(dateTo);
    }

    private BigDecimal estimatedLaborCost(ProjectWorker assignment) {
        if (assignment.getStartDate() == null) {
            return BigDecimal.ZERO;
        }
        LocalDate end = assignment.getEndDate() == null ? LocalDate.now() : assignment.getEndDate();
        if (end.isBefore(assignment.getStartDate())) {
            return BigDecimal.ZERO;
        }
        long days = ChronoUnit.DAYS.between(assignment.getStartDate(), end) + 1;
        return assignment.getAgreedDailyRate().multiply(BigDecimal.valueOf(days));
    }

    private String stockStatus(Material material) {
        if (material.getCurrentStock().compareTo(BigDecimal.ZERO) <= 0) {
            return "OUT_OF_STOCK";
        }
        if (material.getCurrentStock().compareTo(material.getMinimumStock()) <= 0) {
            return "LOW_STOCK";
        }
        return "NORMAL";
    }

    private boolean matchesCategory(Material material, String category) {
        return category == null || category.isBlank()
                || (material.getCategory() != null && material.getCategory().equalsIgnoreCase(category.trim()));
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}

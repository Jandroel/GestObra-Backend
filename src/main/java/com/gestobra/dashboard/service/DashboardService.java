package com.gestobra.dashboard.service;

import com.gestobra.costs.dto.ProjectCostSummaryResponse;
import com.gestobra.costs.service.ProjectCostService;
import com.gestobra.dailylogs.mapper.DailyLogMapper;
import com.gestobra.dailylogs.repository.DailyLogRepository;
import com.gestobra.dashboard.dto.*;
import com.gestobra.inventory.mapper.InventoryMovementMapper;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.repository.MaterialRepository;
import com.gestobra.progress.mapper.ProgressReportMapper;
import com.gestobra.progress.repository.ProgressReportRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.mapper.PurchaseMapper;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskStatus;
import com.gestobra.tasks.mapper.TaskMapper;
import com.gestobra.tasks.repository.TaskRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final ProjectCostService projectCostService;
    private final MaterialRepository materialRepository;
    private final TaskRepository taskRepository;
    private final ProgressReportRepository progressReportRepository;
    private final PurchaseRepository purchaseRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final DailyLogRepository dailyLogRepository;

    public DashboardService(ProjectRepository projectRepository,
                            ProjectCostService projectCostService,
                            MaterialRepository materialRepository,
                            TaskRepository taskRepository,
                            ProgressReportRepository progressReportRepository,
                            PurchaseRepository purchaseRepository,
                            InventoryMovementRepository inventoryMovementRepository,
                            DailyLogRepository dailyLogRepository) {
        this.projectRepository = projectRepository;
        this.projectCostService = projectCostService;
        this.materialRepository = materialRepository;
        this.taskRepository = taskRepository;
        this.progressReportRepository = progressReportRepository;
        this.purchaseRepository = purchaseRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.dailyLogRepository = dailyLogRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse summary() {
        List<Project> projects = projectRepository.findAll();
        List<ProjectCostSummaryResponse> costSummaries = projects.stream().map(projectCostService::buildSummary).toList();
        List<ProjectCostSummaryResponse> overBudget = costSummaries.stream()
                .filter(ProjectCostSummaryResponse::isOverBudget)
                .sorted(Comparator.comparing(ProjectCostSummaryResponse::budgetVariance).reversed())
                .limit(8)
                .toList();
        List<ProjectCostSummaryResponse> overdue = projects.stream()
                .filter(this::isOverdueProject)
                .map(projectCostService::buildSummary)
                .limit(8)
                .toList();
        List<InventoryAlertResponse> inventoryAlerts = inventoryAlerts();
        List<TaskAlertResponse> taskAlerts = taskAlerts();
        var recentProgress = progressReportRepository
                .search(null, null, null, null, null, null, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "reportDate")))
                .getContent()
                .stream()
                .map(report -> ProgressReportMapper.toResponse(report, List.of()))
                .toList();
        var recentMovements = inventoryMovementRepository.findRecent(PageRequest.of(0, 5)).stream()
                .map(InventoryMovementMapper::toResponse)
                .toList();
        var recentPurchases = purchaseRepository.search(null, null, null, null, null, null, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "purchaseDate")))
                .getContent()
                .stream()
                .map(PurchaseMapper::toSummary)
                .toList();
        var recentDailyLogs = dailyLogRepository.findRecent(PageRequest.of(0, 5))
                .map(DailyLogMapper::toResponse)
                .getContent();

        return new DashboardSummaryResponse(
                kpis(projects, costSummaries, inventoryAlerts, taskAlerts),
                projectStatusSummary(projects),
                costSummary(costSummaries),
                inventoryAlerts,
                taskAlerts,
                recentProgress,
                recentMovements,
                recentPurchases,
                recentDailyLogs,
                overBudget,
                overdue,
                recentActivity(recentProgress, recentPurchases, recentMovements, recentDailyLogs)
        );
    }

    @Transactional(readOnly = true)
    public List<ProjectStatusSummaryResponse> projectStatusSummary() {
        return projectStatusSummary(projectRepository.findAll());
    }

    @Transactional(readOnly = true)
    public DashboardCostSummaryResponse costSummary() {
        return costSummary(projectRepository.findAll().stream().map(projectCostService::buildSummary).toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryAlertResponse> inventoryAlerts() {
        return materialRepository.findLowStockMaterials().stream()
                .map(this::toInventoryAlert)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskAlertResponse> taskAlerts() {
        List<TaskAlertResponse> overdue = taskRepository.findOverdue(PageRequest.of(0, 10, Sort.by("dueDate")))
                .map(this::toTaskAlert)
                .getContent();
        List<TaskAlertResponse> critical = taskRepository.findCriticalPending(PageRequest.of(0, 10, Sort.by("dueDate")))
                .map(this::toTaskAlert)
                .getContent();
        return java.util.stream.Stream.concat(overdue.stream(), critical.stream())
                .distinct()
                .limit(12)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RecentActivityResponse> recentActivity() {
        DashboardSummaryResponse summary = summary();
        return summary.recentActivity();
    }

    private DashboardKpisResponse kpis(List<Project> projects,
                                       List<ProjectCostSummaryResponse> costSummaries,
                                       List<InventoryAlertResponse> inventoryAlerts,
                                       List<TaskAlertResponse> taskAlerts) {
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        long purchasesThisMonth = purchaseRepository.search(null, null, null, null, monthStart, LocalDate.now(), Pageable.unpaged()).getTotalElements();
        long receivedPurchasesThisMonth = purchaseRepository.search(null, PurchaseStatus.RECEIVED, null, null, monthStart, LocalDate.now(), Pageable.unpaged()).getTotalElements();
        long recentProgressCount = progressReportRepository.search(null, null, null, monthStart, LocalDate.now(), null, Pageable.unpaged()).getTotalElements();
        BigDecimal averageProgress = projects.isEmpty()
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(projects.stream().mapToInt(Project::getProgressPercentage).average().orElse(0)).setScale(2, RoundingMode.HALF_UP);
        DashboardCostSummaryResponse costs = costSummary(costSummaries);
        return new DashboardKpisResponse(
                projects.size(),
                projects.stream().filter(project -> project.getStatus() == ProjectStatus.IN_PROGRESS).count(),
                projects.stream().filter(project -> project.getStatus() == ProjectStatus.COMPLETED).count(),
                projects.stream().filter(project -> project.getStatus() == ProjectStatus.PAUSED).count(),
                projects.stream().filter(project -> project.getStatus() == ProjectStatus.CANCELLED).count(),
                projects.stream().filter(this::isOverdueProject).count(),
                averageProgress,
                costs.estimatedBudgetTotal(),
                costs.actualCostTotal(),
                costs.budgetVarianceTotal(),
                costs.overBudgetProjects(),
                inventoryAlerts.stream().filter(alert -> "LOW_STOCK".equals(alert.stockStatus())).count(),
                inventoryAlerts.stream().filter(alert -> "OUT_OF_STOCK".equals(alert.stockStatus())).count(),
                taskRepository.findAll().stream().filter(this::isPendingTask).count(),
                taskAlerts.stream().filter(TaskAlertResponse::overdue).count(),
                taskAlerts.stream().filter(TaskAlertResponse::critical).count(),
                purchasesThisMonth,
                receivedPurchasesThisMonth,
                recentProgressCount
        );
    }

    private List<ProjectStatusSummaryResponse> projectStatusSummary(List<Project> projects) {
        return Arrays.stream(ProjectStatus.values())
                .map(status -> new ProjectStatusSummaryResponse(status, projects.stream().filter(project -> project.getStatus() == status).count()))
                .toList();
    }

    private DashboardCostSummaryResponse costSummary(List<ProjectCostSummaryResponse> summaries) {
        BigDecimal estimated = summaries.stream().map(ProjectCostSummaryResponse::estimatedBudget).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actual = summaries.stream().map(ProjectCostSummaryResponse::actualCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = estimated.subtract(actual);
        BigDecimal variance = actual.subtract(estimated);
        BigDecimal averageUsage = summaries.isEmpty()
                ? BigDecimal.ZERO
                : summaries.stream().map(ProjectCostSummaryResponse::budgetUsagePercentage).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(summaries.size()), 2, RoundingMode.HALF_UP);
        return new DashboardCostSummaryResponse(
                estimated,
                actual,
                remaining,
                variance,
                averageUsage,
                summaries.stream().filter(ProjectCostSummaryResponse::isOverBudget).count()
        );
    }

    private InventoryAlertResponse toInventoryAlert(Material material) {
        return new InventoryAlertResponse(
                material.getId(),
                material.getSku(),
                material.getName(),
                material.getCurrentStock(),
                material.getMinimumStock(),
                stockStatus(material)
        );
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

    private TaskAlertResponse toTaskAlert(Task task) {
        return new TaskAlertResponse(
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

    private boolean isPendingTask(Task task) {
        return task.getStatus() != TaskStatus.DONE && task.getStatus() != TaskStatus.CANCELLED;
    }

    private boolean isOverdueProject(Project project) {
        return project.getEndDate() != null
                && project.getEndDate().isBefore(LocalDate.now())
                && project.getStatus() != ProjectStatus.COMPLETED
                && project.getStatus() != ProjectStatus.CANCELLED
                && project.getProgressPercentage() < 100;
    }

    private List<RecentActivityResponse> recentActivity(List<?> progress,
                                                        List<?> purchases,
                                                        List<?> movements,
                                                        List<?> dailyLogs) {
        List<RecentActivityResponse> activities = new java.util.ArrayList<>();
        progress.forEach(item -> {
            var report = (com.gestobra.progress.dto.ProgressReportResponse) item;
            activities.add(new RecentActivityResponse("PROGRESS", report.project().code() + " progress " + report.percentage() + "%", report.description(), report.id(), report.createdAt()));
        });
        purchases.forEach(item -> {
            var purchase = (com.gestobra.purchases.dto.PurchaseSummaryResponse) item;
            activities.add(new RecentActivityResponse("PURCHASE", purchase.purchaseNumber(), purchase.status().name(), purchase.id(), purchase.purchaseDate().atStartOfDay()));
        });
        movements.forEach(item -> {
            var movement = (com.gestobra.inventory.dto.InventoryMovementResponse) item;
            activities.add(new RecentActivityResponse("INVENTORY", movement.material().sku(), movement.type().name(), movement.id(), movement.createdAt()));
        });
        dailyLogs.forEach(item -> {
            var log = (com.gestobra.dailylogs.dto.DailyLogResponse) item;
            activities.add(new RecentActivityResponse("DAILY_LOG", log.project().code(), log.summary(), log.id(), log.createdAt()));
        });
        return activities.stream()
                .sorted(Comparator.comparing(RecentActivityResponse::activityAt).reversed())
                .limit(12)
                .toList();
    }
}

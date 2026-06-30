package com.gestobra.costs.service;

import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.costs.dto.*;
import com.gestobra.costs.entity.ProjectExpense;
import com.gestobra.costs.enums.ExpenseCategory;
import com.gestobra.costs.mapper.ProjectExpenseMapper;
import com.gestobra.costs.repository.ProjectExpenseRepository;
import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.inventory.mapper.InventoryMovementMapper;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.mapper.PurchaseMapper;
import com.gestobra.purchases.repository.PurchaseRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ProjectCostService {

    private static final Set<InventoryMovementType> INVENTORY_COST_TYPES = Set.of(
            InventoryMovementType.OUT,
            InventoryMovementType.LOSS
    );

    private final ProjectRepository projectRepository;
    private final PurchaseRepository purchaseRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProjectWorkerRepository projectWorkerRepository;
    private final ProjectExpenseRepository projectExpenseRepository;

    public ProjectCostService(ProjectRepository projectRepository,
                              PurchaseRepository purchaseRepository,
                              InventoryMovementRepository inventoryMovementRepository,
                              ProjectWorkerRepository projectWorkerRepository,
                              ProjectExpenseRepository projectExpenseRepository) {
        this.projectRepository = projectRepository;
        this.purchaseRepository = purchaseRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.projectWorkerRepository = projectWorkerRepository;
        this.projectExpenseRepository = projectExpenseRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProjectCostSummaryResponse> projectSummaries(String search,
                                                            ProjectStatus status,
                                                            UUID clientId,
                                                            Pageable pageable) {
        return projectRepository.search(normalizeOptional(search), status, null, clientId, null, null, null, pageable)
                .map(this::buildSummary);
    }

    @Transactional(readOnly = true)
    public ProjectCostSummaryResponse summary(UUID projectId) {
        return buildSummary(findProject(projectId));
    }

    @Transactional(readOnly = true)
    public ProjectBudgetComparisonResponse comparison(UUID projectId) {
        ProjectCostSummaryResponse summary = summary(projectId);
        return new ProjectBudgetComparisonResponse(
                summary.projectId(),
                summary.projectCode(),
                summary.projectName(),
                summary.estimatedBudget(),
                summary.actualCost(),
                summary.remainingBudget(),
                summary.budgetVariance(),
                summary.budgetUsagePercentage(),
                summary.isOverBudget()
        );
    }

    @Transactional(readOnly = true)
    public ProjectCostBreakdownResponse breakdown(UUID projectId) {
        Project project = findProject(projectId);
        ProjectCostSummaryResponse summary = buildSummary(project);
        Pageable recent = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "expenseDate"));
        List<ProjectExpenseResponse> expenses = projectExpenseRepository
                .search(null, projectId, null, null, null, null, recent)
                .getContent()
                .stream()
                .map(ProjectExpenseMapper::toResponse)
                .toList();
        List<Purchase> purchases = purchaseRepository
                .search(null, null, null, projectId, null, null, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "purchaseDate")))
                .getContent();
        List<InventoryMovement> movements = inventoryMovementRepository
                .search(null, null, projectId, null, null, null, null, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "movementDate")))
                .getContent();
        return new ProjectCostBreakdownResponse(
                ProjectWorkerMapper.toProjectBrief(project),
                summary,
                derivedCategories(summary),
                expenses,
                purchases.stream().map(PurchaseMapper::toSummary).toList(),
                movements.stream().map(InventoryMovementMapper::toResponse).toList()
        );
    }

    @Transactional(readOnly = true)
    public List<CostCategorySummaryResponse> additionalExpenseCategories(UUID projectId,
                                                                         LocalDate dateFrom,
                                                                         LocalDate dateTo) {
        List<Object[]> rows = projectExpenseRepository.categorySummary(projectId, dateFrom, dateTo);
        BigDecimal total = rows.stream()
                .map(row -> (BigDecimal) row[1])
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return rows.stream()
                .map(row -> new CostCategorySummaryResponse(((ExpenseCategory) row[0]).name(), (BigDecimal) row[1], percentage((BigDecimal) row[1], total)))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ProjectCostSummaryResponse> overBudgetProjects(Pageable pageable) {
        List<ProjectCostSummaryResponse> summaries = projectRepository.findAll().stream()
                .map(this::buildSummary)
                .filter(ProjectCostSummaryResponse::isOverBudget)
                .toList();
        return toPage(summaries, pageable);
    }

    @Transactional
    public ProjectCostSummaryResponse refreshProjectActualCost(UUID projectId) {
        Project project = findProject(projectId);
        ProjectCostSummaryResponse summary = buildSummary(project);
        project.setActualCost(summary.actualCost());
        projectRepository.save(project);
        return summary;
    }

    public ProjectCostSummaryResponse buildSummary(Project project) {
        BigDecimal purchaseCost = purchaseCost(project.getId());
        BigDecimal inventoryCost = inventoryCost(project.getId());
        BigDecimal laborCost = laborCost(project);
        BigDecimal additionalExpenses = nullSafe(projectExpenseRepository.sumActiveByProjectId(project.getId()));
        BigDecimal actualCost = purchaseCost.add(inventoryCost).add(laborCost).add(additionalExpenses);
        BigDecimal estimatedBudget = nullSafe(project.getEstimatedBudget());
        BigDecimal remainingBudget = estimatedBudget.subtract(actualCost);
        BigDecimal budgetVariance = actualCost.subtract(estimatedBudget);
        return new ProjectCostSummaryResponse(
                project.getId(),
                project.getCode(),
                project.getName(),
                estimatedBudget,
                purchaseCost,
                inventoryCost,
                laborCost,
                additionalExpenses,
                actualCost,
                remainingBudget,
                budgetVariance,
                percentage(actualCost, estimatedBudget),
                actualCost.compareTo(estimatedBudget) > 0,
                LocalDateTime.now()
        );
    }

    private BigDecimal purchaseCost(UUID projectId) {
        return purchaseRepository.search(null, PurchaseStatus.RECEIVED, null, projectId, null, null, Pageable.unpaged())
                .getContent()
                .stream()
                .map(Purchase::getTotal)
                .map(this::nullSafe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal inventoryCost(UUID projectId) {
        return inventoryMovementRepository.search(null, null, projectId, null, null, null, null, Pageable.unpaged())
                .getContent()
                .stream()
                .filter(movement -> INVENTORY_COST_TYPES.contains(movement.getType()))
                .filter(movement -> !isAlreadyCountedPurchaseCost(movement, projectId))
                .map(InventoryMovement::getTotalCost)
                .map(this::nullSafe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean isAlreadyCountedPurchaseCost(InventoryMovement movement, UUID projectId) {
        return movement.getPurchase() != null
                && movement.getPurchase().getProject() != null
                && projectId.equals(movement.getPurchase().getProject().getId());
    }

    private BigDecimal laborCost(Project project) {
        return projectWorkerRepository.search(null, null, project.getId(), Pageable.unpaged())
                .getContent()
                .stream()
                .filter(assignment -> assignment.getStatus() != AssignmentStatus.CANCELLED)
                .map(assignment -> laborCost(project, assignment))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal laborCost(Project project, ProjectWorker assignment) {
        if (assignment.getStartDate() == null) {
            return BigDecimal.ZERO;
        }
        LocalDate end = assignment.getEndDate() != null ? assignment.getEndDate() : openAssignmentEnd(project);
        if (end.isBefore(assignment.getStartDate())) {
            return BigDecimal.ZERO;
        }
        long days = ChronoUnit.DAYS.between(assignment.getStartDate(), end) + 1;
        return nullSafe(assignment.getAgreedDailyRate()).multiply(BigDecimal.valueOf(days));
    }

    private LocalDate openAssignmentEnd(Project project) {
        LocalDate today = LocalDate.now();
        if (project.getEndDate() != null && project.getEndDate().isBefore(today)) {
            return project.getEndDate();
        }
        return today;
    }

    private List<CostCategorySummaryResponse> derivedCategories(ProjectCostSummaryResponse summary) {
        BigDecimal total = summary.actualCost();
        return List.of(
                new CostCategorySummaryResponse("PURCHASES", summary.purchaseCost(), percentage(summary.purchaseCost(), total)),
                new CostCategorySummaryResponse("INVENTORY", summary.inventoryCost(), percentage(summary.inventoryCost(), total)),
                new CostCategorySummaryResponse("LABOR", summary.laborCost(), percentage(summary.laborCost(), total)),
                new CostCategorySummaryResponse("ADDITIONAL_EXPENSES", summary.additionalExpenses(), percentage(summary.additionalExpenses(), total))
        );
    }

    private Project findProject(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private BigDecimal percentage(BigDecimal value, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return nullSafe(value)
                .multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private Page<ProjectCostSummaryResponse> toPage(List<ProjectCostSummaryResponse> values, Pageable pageable) {
        if (pageable.isUnpaged()) {
            return new PageImpl<>(values);
        }
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), values.size());
        List<ProjectCostSummaryResponse> content = start >= values.size() ? List.of() : values.subList(start, end);
        return new PageImpl<>(content, pageable, values.size());
    }
}

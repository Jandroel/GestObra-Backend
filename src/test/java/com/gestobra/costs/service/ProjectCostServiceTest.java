package com.gestobra.costs.service;

import com.gestobra.costs.repository.ProjectExpenseRepository;
import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.repository.PurchaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectCostServiceTest {

    @Mock
    ProjectRepository projectRepository;

    @Mock
    PurchaseRepository purchaseRepository;

    @Mock
    InventoryMovementRepository inventoryMovementRepository;

    @Mock
    ProjectWorkerRepository projectWorkerRepository;

    @Mock
    ProjectExpenseRepository projectExpenseRepository;

    @InjectMocks
    ProjectCostService projectCostService;

    @Test
    void shouldBuildSummaryFromPurchasesInventoryLaborAndExpenses() {
        UUID projectId = UUID.randomUUID();
        Project project = project(projectId, BigDecimal.valueOf(1000));
        Purchase receivedPurchase = purchase(project, BigDecimal.valueOf(200), PurchaseStatus.RECEIVED);
        InventoryMovement directPurchaseMovement = movement(InventoryMovementType.OUT, BigDecimal.valueOf(999));
        directPurchaseMovement.setPurchase(receivedPurchase);
        when(purchaseRepository.search(isNull(), eq(PurchaseStatus.RECEIVED), isNull(), eq(projectId), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(receivedPurchase)));
        when(inventoryMovementRepository.search(isNull(), isNull(), eq(projectId), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(
                        movement(InventoryMovementType.OUT, BigDecimal.valueOf(100)),
                        movement(InventoryMovementType.LOSS, BigDecimal.valueOf(50)),
                        movement(InventoryMovementType.RETURN, BigDecimal.valueOf(25)),
                        directPurchaseMovement
                )));
        when(projectWorkerRepository.search(isNull(), isNull(), eq(projectId), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(
                        assignment(AssignmentStatus.ACTIVE, BigDecimal.TEN, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 3)),
                        assignment(AssignmentStatus.CANCELLED, BigDecimal.valueOf(999), LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 1))
                )));
        when(projectExpenseRepository.sumActiveByProjectId(projectId)).thenReturn(BigDecimal.valueOf(40));

        var summary = projectCostService.buildSummary(project);

        assertThat(summary.purchaseCost()).isEqualByComparingTo("200");
        assertThat(summary.inventoryCost()).isEqualByComparingTo("150");
        assertThat(summary.laborCost()).isEqualByComparingTo("30");
        assertThat(summary.additionalExpenses()).isEqualByComparingTo("40");
        assertThat(summary.actualCost()).isEqualByComparingTo("420");
        assertThat(summary.remainingBudget()).isEqualByComparingTo("580");
        assertThat(summary.budgetUsagePercentage()).isEqualByComparingTo("42.00");
        assertThat(summary.isOverBudget()).isFalse();
    }

    @Test
    void shouldRefreshProjectActualCost() {
        UUID projectId = UUID.randomUUID();
        Project project = project(projectId, BigDecimal.valueOf(100));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(purchaseRepository.search(isNull(), eq(PurchaseStatus.RECEIVED), isNull(), eq(projectId), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(purchase(project, BigDecimal.valueOf(120), PurchaseStatus.RECEIVED))));
        when(inventoryMovementRepository.search(isNull(), isNull(), eq(projectId), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(projectWorkerRepository.search(isNull(), isNull(), eq(projectId), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
        when(projectExpenseRepository.sumActiveByProjectId(projectId)).thenReturn(BigDecimal.ZERO);

        var summary = projectCostService.refreshProjectActualCost(projectId);

        assertThat(summary.isOverBudget()).isTrue();
        assertThat(project.getActualCost()).isEqualByComparingTo("120");
        verify(projectRepository).save(project);
    }

    private Project project(UUID id, BigDecimal budget) {
        Project project = new Project();
        project.setId(id);
        project.setCode("PRJ-1");
        project.setName("Demo project");
        project.setEstimatedBudget(budget);
        return project;
    }

    private Purchase purchase(Project project, BigDecimal total, PurchaseStatus status) {
        Purchase purchase = new Purchase();
        purchase.setId(UUID.randomUUID());
        purchase.setProject(project);
        purchase.setPurchaseNumber("PUR-1");
        purchase.setPurchaseDate(LocalDate.of(2026, 6, 20));
        purchase.setStatus(status);
        purchase.setTotal(total);
        return purchase;
    }

    private InventoryMovement movement(InventoryMovementType type, BigDecimal totalCost) {
        InventoryMovement movement = new InventoryMovement();
        movement.setId(UUID.randomUUID());
        movement.setType(type);
        movement.setTotalCost(totalCost);
        return movement;
    }

    private ProjectWorker assignment(AssignmentStatus status, BigDecimal dailyRate, LocalDate start, LocalDate end) {
        ProjectWorker assignment = new ProjectWorker();
        assignment.setId(UUID.randomUUID());
        assignment.setStatus(status);
        assignment.setAgreedDailyRate(dailyRate);
        assignment.setStartDate(start);
        assignment.setEndDate(end);
        return assignment;
    }
}

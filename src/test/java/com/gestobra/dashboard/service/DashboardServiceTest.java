package com.gestobra.dashboard.service;

import com.gestobra.costs.dto.ProjectCostSummaryResponse;
import com.gestobra.costs.service.ProjectCostService;
import com.gestobra.dailylogs.repository.DailyLogRepository;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.repository.MaterialRepository;
import com.gestobra.progress.repository.ProgressReportRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.tasks.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    ProjectRepository projectRepository;

    @Mock
    ProjectCostService projectCostService;

    @Mock
    MaterialRepository materialRepository;

    @Mock
    TaskRepository taskRepository;

    @Mock
    ProgressReportRepository progressReportRepository;

    @Mock
    PurchaseRepository purchaseRepository;

    @Mock
    InventoryMovementRepository inventoryMovementRepository;

    @Mock
    DailyLogRepository dailyLogRepository;

    @InjectMocks
    DashboardService dashboardService;

    @Test
    void shouldCountProjectsByStatus() {
        when(projectRepository.findAll()).thenReturn(List.of(
                project(ProjectStatus.IN_PROGRESS),
                project(ProjectStatus.IN_PROGRESS),
                project(ProjectStatus.COMPLETED)
        ));

        var response = dashboardService.projectStatusSummary();

        assertThat(response).anySatisfy(item -> {
            assertThat(item.status()).isEqualTo(ProjectStatus.IN_PROGRESS);
            assertThat(item.count()).isEqualTo(2);
        });
        assertThat(response).anySatisfy(item -> {
            assertThat(item.status()).isEqualTo(ProjectStatus.COMPLETED);
            assertThat(item.count()).isEqualTo(1);
        });
    }

    @Test
    void shouldBuildCostSummaryTotals() {
        Project first = project(ProjectStatus.IN_PROGRESS);
        Project second = project(ProjectStatus.PAUSED);
        when(projectRepository.findAll()).thenReturn(List.of(first, second));
        when(projectCostService.buildSummary(first)).thenReturn(summary(first, 1000, 700, false));
        when(projectCostService.buildSummary(second)).thenReturn(summary(second, 500, 650, true));

        var response = dashboardService.costSummary();

        assertThat(response.estimatedBudgetTotal()).isEqualByComparingTo("1500");
        assertThat(response.actualCostTotal()).isEqualByComparingTo("1350");
        assertThat(response.remainingBudgetTotal()).isEqualByComparingTo("150");
        assertThat(response.overBudgetProjects()).isEqualTo(1);
    }

    @Test
    void shouldMapInventoryAlertsFromLowStockMaterials() {
        Material material = material(BigDecimal.ZERO, BigDecimal.valueOf(5));
        when(materialRepository.findLowStockMaterials()).thenReturn(List.of(material));

        var response = dashboardService.inventoryAlerts();

        assertThat(response).hasSize(1);
        assertThat(response.get(0).sku()).isEqualTo("MAT-1");
        assertThat(response.get(0).stockStatus()).isEqualTo("OUT_OF_STOCK");
    }

    private Project project(ProjectStatus status) {
        Project project = new Project();
        project.setId(UUID.randomUUID());
        project.setCode("PRJ-1");
        project.setName("Demo project");
        project.setStatus(status);
        project.setProgressPercentage(50);
        project.setEstimatedBudget(BigDecimal.valueOf(1000));
        return project;
    }

    private ProjectCostSummaryResponse summary(Project project, int budget, int actual, boolean overBudget) {
        return new ProjectCostSummaryResponse(
                project.getId(),
                project.getCode(),
                project.getName(),
                BigDecimal.valueOf(budget),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.valueOf(actual),
                BigDecimal.valueOf(budget - actual),
                BigDecimal.valueOf(actual - budget),
                BigDecimal.valueOf(actual).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(budget)),
                overBudget,
                LocalDateTime.now()
        );
    }

    private Material material(BigDecimal stock, BigDecimal minimum) {
        Material material = new Material();
        material.setId(UUID.randomUUID());
        material.setSku("MAT-1");
        material.setName("Cement");
        material.setUnit(MaterialUnit.BAG);
        material.setStatus(MaterialStatus.ACTIVE);
        material.setCurrentStock(stock);
        material.setMinimumStock(minimum);
        material.setReferenceCost(BigDecimal.TEN);
        return material;
    }
}

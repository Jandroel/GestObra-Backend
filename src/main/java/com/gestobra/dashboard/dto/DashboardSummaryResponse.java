package com.gestobra.dashboard.dto;

import com.gestobra.costs.dto.ProjectCostSummaryResponse;
import com.gestobra.dailylogs.dto.DailyLogResponse;
import com.gestobra.inventory.dto.InventoryMovementResponse;
import com.gestobra.progress.dto.ProgressReportResponse;
import com.gestobra.purchases.dto.PurchaseSummaryResponse;

import java.util.List;

public record DashboardSummaryResponse(
        DashboardKpisResponse kpis,
        List<ProjectStatusSummaryResponse> projectStatusSummary,
        DashboardCostSummaryResponse costSummary,
        List<InventoryAlertResponse> inventoryAlerts,
        List<TaskAlertResponse> taskAlerts,
        List<ProgressReportResponse> recentProgress,
        List<InventoryMovementResponse> recentInventoryMovements,
        List<PurchaseSummaryResponse> recentPurchases,
        List<DailyLogResponse> recentDailyLogs,
        List<ProjectCostSummaryResponse> overBudgetProjects,
        List<ProjectCostSummaryResponse> overdueProjects,
        List<RecentActivityResponse> recentActivity
) {
}

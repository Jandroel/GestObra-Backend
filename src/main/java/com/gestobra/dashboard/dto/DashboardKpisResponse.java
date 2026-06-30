package com.gestobra.dashboard.dto;

import java.math.BigDecimal;

public record DashboardKpisResponse(
        long totalProjects,
        long activeProjects,
        long completedProjects,
        long pausedProjects,
        long cancelledProjects,
        long overdueProjects,
        BigDecimal averageProgress,
        BigDecimal estimatedBudgetTotal,
        BigDecimal actualCostTotal,
        BigDecimal budgetVarianceTotal,
        long overBudgetProjects,
        long lowStockMaterials,
        long outOfStockMaterials,
        long pendingTasks,
        long overdueTasks,
        long criticalPendingTasks,
        long purchasesThisMonth,
        long receivedPurchasesThisMonth,
        long recentProgressCount
) {
}

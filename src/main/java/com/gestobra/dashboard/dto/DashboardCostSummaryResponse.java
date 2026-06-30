package com.gestobra.dashboard.dto;

import java.math.BigDecimal;

public record DashboardCostSummaryResponse(
        BigDecimal estimatedBudgetTotal,
        BigDecimal actualCostTotal,
        BigDecimal remainingBudgetTotal,
        BigDecimal budgetVarianceTotal,
        BigDecimal averageBudgetUsagePercentage,
        long overBudgetProjects
) {
}

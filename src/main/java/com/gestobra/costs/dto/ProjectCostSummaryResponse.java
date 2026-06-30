package com.gestobra.costs.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectCostSummaryResponse(
        UUID projectId,
        String projectCode,
        String projectName,
        BigDecimal estimatedBudget,
        BigDecimal purchaseCost,
        BigDecimal inventoryCost,
        BigDecimal laborCost,
        BigDecimal additionalExpenses,
        BigDecimal actualCost,
        BigDecimal remainingBudget,
        BigDecimal budgetVariance,
        BigDecimal budgetUsagePercentage,
        boolean isOverBudget,
        LocalDateTime calculatedAt
) {
}

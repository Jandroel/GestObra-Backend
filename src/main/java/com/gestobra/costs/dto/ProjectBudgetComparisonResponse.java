package com.gestobra.costs.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProjectBudgetComparisonResponse(
        UUID projectId,
        String projectCode,
        String projectName,
        BigDecimal estimatedBudget,
        BigDecimal actualCost,
        BigDecimal remainingBudget,
        BigDecimal budgetVariance,
        BigDecimal budgetUsagePercentage,
        boolean isOverBudget
) {
}

package com.gestobra.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProjectCostsReportResponse(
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
        BigDecimal budgetUsagePercentage,
        boolean overBudget
) {
}

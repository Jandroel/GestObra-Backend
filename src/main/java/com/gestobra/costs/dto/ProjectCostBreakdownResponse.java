package com.gestobra.costs.dto;

import com.gestobra.inventory.dto.InventoryMovementResponse;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;
import com.gestobra.purchases.dto.PurchaseSummaryResponse;

import java.util.List;

public record ProjectCostBreakdownResponse(
        ProjectBriefResponse project,
        ProjectCostSummaryResponse summary,
        List<CostCategorySummaryResponse> categories,
        List<ProjectExpenseResponse> recentExpenses,
        List<PurchaseSummaryResponse> recentPurchases,
        List<InventoryMovementResponse> recentInventoryMovements
) {
}

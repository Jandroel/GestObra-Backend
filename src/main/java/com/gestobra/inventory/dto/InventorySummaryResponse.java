package com.gestobra.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public record InventorySummaryResponse(
        long totalMaterials,
        long activeMaterials,
        long lowStockMaterials,
        long outOfStockMaterials,
        BigDecimal totalStockValue,
        List<InventoryMovementResponse> recentMovements,
        List<StockAlertResponse> stockAlerts
) {
}

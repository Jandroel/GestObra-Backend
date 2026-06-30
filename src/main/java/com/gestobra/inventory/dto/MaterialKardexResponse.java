package com.gestobra.inventory.dto;

import com.gestobra.materials.dto.MaterialSummaryResponse;
import com.gestobra.materials.enums.StockStatus;

import java.math.BigDecimal;
import java.util.List;

public record MaterialKardexResponse(
        MaterialSummaryResponse material,
        List<InventoryMovementResponse> movements,
        BigDecimal currentStock,
        BigDecimal minimumStock,
        StockStatus stockStatus
) {
}

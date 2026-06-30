package com.gestobra.inventory.dto;

import com.gestobra.materials.dto.MaterialSummaryResponse;

import java.math.BigDecimal;

public record StockAlertResponse(
        MaterialSummaryResponse material,
        BigDecimal minimumStock,
        BigDecimal shortage
) {
}

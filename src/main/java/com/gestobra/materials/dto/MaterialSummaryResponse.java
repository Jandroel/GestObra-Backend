package com.gestobra.materials.dto;

import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.enums.StockStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record MaterialSummaryResponse(
        UUID id,
        String sku,
        String name,
        MaterialUnit unit,
        BigDecimal currentStock,
        MaterialStatus status,
        StockStatus stockStatus
) {
}

package com.gestobra.purchases.dto;

import com.gestobra.materials.dto.MaterialSummaryResponse;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseItemResponse(
        UUID id,
        MaterialSummaryResponse material,
        String description,
        BigDecimal quantity,
        BigDecimal unitCost,
        BigDecimal total
) {
}

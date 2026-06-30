package com.gestobra.dashboard.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryAlertResponse(
        UUID materialId,
        String sku,
        String name,
        BigDecimal currentStock,
        BigDecimal minimumStock,
        String stockStatus
) {
}

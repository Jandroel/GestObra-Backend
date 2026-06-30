package com.gestobra.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryStockReportResponse(
        UUID materialId,
        String sku,
        String materialName,
        String category,
        BigDecimal currentStock,
        BigDecimal minimumStock,
        BigDecimal referenceCost,
        BigDecimal stockValue,
        String stockStatus
) {
}

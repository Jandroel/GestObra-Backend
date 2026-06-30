package com.gestobra.reports.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record MaterialUsageReportResponse(
        UUID materialId,
        String sku,
        String materialName,
        UUID projectId,
        String projectName,
        BigDecimal totalQuantity,
        BigDecimal totalCost
) {
}

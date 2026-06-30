package com.gestobra.reports.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ReportFilterRequest(
        UUID projectId,
        UUID clientId,
        UUID supplierId,
        UUID materialId,
        UUID workerId,
        String status,
        String priority,
        String category,
        LocalDate dateFrom,
        LocalDate dateTo,
        String format
) {
}

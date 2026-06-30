package com.gestobra.reports.dto;

import com.gestobra.reports.enums.ReportExportStatus;

import java.time.LocalDateTime;

public record ReportExportResponse(
        String reportType,
        String format,
        ReportExportStatus status,
        String message,
        String fileUrl,
        LocalDateTime generatedAt
) {
}

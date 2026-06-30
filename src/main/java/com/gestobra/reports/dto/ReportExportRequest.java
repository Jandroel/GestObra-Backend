package com.gestobra.reports.dto;

import jakarta.validation.constraints.NotBlank;

public record ReportExportRequest(
        @NotBlank(message = "Report type is required")
        String reportType,

        @NotBlank(message = "Export format is required")
        String format,

        ReportFilterRequest filters
) {
}

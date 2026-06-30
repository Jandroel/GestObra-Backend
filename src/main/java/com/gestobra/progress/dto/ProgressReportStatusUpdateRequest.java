package com.gestobra.progress.dto;

import com.gestobra.progress.enums.ProgressReportStatus;
import jakarta.validation.constraints.NotNull;

public record ProgressReportStatusUpdateRequest(
        @NotNull(message = "Status is required")
        ProgressReportStatus status
) {
}

package com.gestobra.progress.dto;

import com.gestobra.progress.enums.ProgressReportStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ProgressReportUpdateRequest(
        @NotNull(message = "Report date is required")
        LocalDate reportDate,

        @NotNull(message = "Percentage is required")
        @Min(value = 0, message = "Percentage cannot be less than 0")
        @Max(value = 100, message = "Percentage cannot be greater than 100")
        Integer percentage,

        @NotBlank(message = "Description is required")
        @Size(max = 1200, message = "Description must be at most 1200 characters")
        String description,

        @Size(max = 1200, message = "Observations must be at most 1200 characters")
        String observations,

        ProgressReportStatus status
) {
}

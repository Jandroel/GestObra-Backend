package com.gestobra.projectworkers.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ProjectWorkerRequest(
        @NotNull(message = "Worker is required")
        UUID workerId,

        @NotBlank(message = "Role on project is required")
        @Size(max = 100, message = "Role on project must be at most 100 characters")
        String roleOnProject,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        LocalDate endDate,

        @NotNull(message = "Agreed daily rate is required")
        @DecimalMin(value = "0.00", message = "Agreed daily rate cannot be negative")
        BigDecimal agreedDailyRate
) {
}

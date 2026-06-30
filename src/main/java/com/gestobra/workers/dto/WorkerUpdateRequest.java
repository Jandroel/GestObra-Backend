package com.gestobra.workers.dto;

import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record WorkerUpdateRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 80, message = "First name must be at most 80 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 80, message = "Last name must be at most 80 characters")
        String lastName,

        @NotBlank(message = "Document number is required")
        @Size(max = 40, message = "Document number must be at most 40 characters")
        String documentNumber,

        @Size(max = 40, message = "Phone must be at most 40 characters")
        String phone,

        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @NotNull(message = "Trade is required")
        WorkerTrade trade,

        @NotNull(message = "Daily rate is required")
        @DecimalMin(value = "0.00", message = "Daily rate cannot be negative")
        BigDecimal dailyRate,

        WorkerStatus status
) {
}

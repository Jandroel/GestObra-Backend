package com.gestobra.projects.dto;

import com.gestobra.projects.enums.ProjectPriority;
import com.gestobra.projects.enums.ProjectStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ProjectUpdateRequest(
        @NotBlank(message = "Project code is required")
        @Size(max = 40, message = "Project code must be at most 40 characters")
        String code,

        @NotBlank(message = "Project name is required")
        @Size(max = 160, message = "Project name must be at most 160 characters")
        String name,

        @Size(max = 800, message = "Description must be at most 800 characters")
        String description,

        @Size(max = 240, message = "Location must be at most 240 characters")
        String location,

        @NotNull(message = "Client is required")
        UUID clientId,

        UUID responsibleUserId,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        LocalDate endDate,

        @NotNull(message = "Estimated budget is required")
        @DecimalMin(value = "0.00", message = "Estimated budget cannot be negative")
        BigDecimal estimatedBudget,

        @Min(value = 0, message = "Progress must be at least 0")
        @Max(value = 100, message = "Progress must be at most 100")
        Integer progressPercentage,

        ProjectStatus status,
        ProjectPriority priority
) {
}

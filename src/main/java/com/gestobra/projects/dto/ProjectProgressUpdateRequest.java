package com.gestobra.projects.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ProjectProgressUpdateRequest(
        @NotNull(message = "Progress percentage is required")
        @Min(value = 0, message = "Progress must be at least 0")
        @Max(value = 100, message = "Progress must be at most 100")
        Integer progressPercentage
) {
}

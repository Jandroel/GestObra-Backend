package com.gestobra.materials.dto;

import com.gestobra.materials.enums.MaterialStatus;
import jakarta.validation.constraints.NotNull;

public record MaterialStatusUpdateRequest(
        @NotNull(message = "Status is required")
        MaterialStatus status
) {
}

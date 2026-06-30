package com.gestobra.projects.dto;

import com.gestobra.projects.enums.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record ProjectStatusUpdateRequest(
        @NotNull(message = "Status is required")
        ProjectStatus status
) {
}

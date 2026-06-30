package com.gestobra.workers.dto;

import com.gestobra.workers.enums.WorkerStatus;
import jakarta.validation.constraints.NotNull;

public record WorkerStatusUpdateRequest(
        @NotNull(message = "Status is required")
        WorkerStatus status
) {
}

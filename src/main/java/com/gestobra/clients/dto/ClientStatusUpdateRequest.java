package com.gestobra.clients.dto;

import com.gestobra.clients.enums.ClientStatus;
import jakarta.validation.constraints.NotNull;

public record ClientStatusUpdateRequest(
        @NotNull(message = "Status is required")
        ClientStatus status
) {
}

package com.gestobra.users.dto;

import com.gestobra.users.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UserStatusUpdateRequest(
        @NotNull(message = "Status is required")
        UserStatus status
) {
}

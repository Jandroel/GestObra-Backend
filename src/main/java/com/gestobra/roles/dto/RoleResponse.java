package com.gestobra.roles.dto;

import com.gestobra.roles.entity.RoleName;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record RoleResponse(
        UUID id,
        RoleName name,
        String description,
        Set<PermissionResponse> permissions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

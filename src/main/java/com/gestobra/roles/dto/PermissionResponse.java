package com.gestobra.roles.dto;

import com.gestobra.roles.entity.PermissionAction;

import java.util.UUID;

public record PermissionResponse(
        UUID id,
        String code,
        String module,
        PermissionAction action,
        String description
) {
}

package com.gestobra.roles.mapper;

import com.gestobra.roles.dto.PermissionResponse;
import com.gestobra.roles.dto.RoleResponse;
import com.gestobra.roles.entity.Permission;
import com.gestobra.roles.entity.Role;

import java.util.Set;
import java.util.stream.Collectors;

public final class RoleMapper {

    private RoleMapper() {
    }

    public static RoleResponse toResponse(Role role) {
        return new RoleResponse(
                role.getId(),
                role.getName(),
                role.getDescription(),
                toPermissionResponses(role.getPermissions()),
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }

    public static PermissionResponse toPermissionResponse(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getCode(),
                permission.getModule(),
                permission.getAction(),
                permission.getDescription()
        );
    }

    private static Set<PermissionResponse> toPermissionResponses(Set<Permission> permissions) {
        return permissions.stream()
                .map(RoleMapper::toPermissionResponse)
                .collect(Collectors.toSet());
    }
}

package com.gestobra.roles.controller;

import com.gestobra.common.response.ApiResponse;
import com.gestobra.roles.dto.PermissionResponse;
import com.gestobra.roles.dto.RoleResponse;
import com.gestobra.roles.service.PermissionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success(200, "Permissions retrieved successfully", permissionService.findAll()));
    }

    @GetMapping("/roles/{roleId}/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> findByRole(@PathVariable UUID roleId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Role permissions retrieved successfully", permissionService.findByRole(roleId)));
    }

    @PatchMapping("/roles/{roleId}/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRolePermissions(@PathVariable UUID roleId,
                                                                           @Valid @RequestBody PermissionIdsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                200,
                "Role permissions updated successfully",
                permissionService.updateRolePermissions(roleId, request.permissionIds())
        ));
    }

    public record PermissionIdsRequest(
            @NotEmpty(message = "At least one permission is required")
            Set<UUID> permissionIds
    ) {
    }
}

package com.gestobra.roles.service;

import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.roles.dto.PermissionResponse;
import com.gestobra.roles.dto.RoleResponse;
import com.gestobra.roles.entity.Permission;
import com.gestobra.roles.entity.Role;
import com.gestobra.roles.mapper.RoleMapper;
import com.gestobra.roles.repository.PermissionRepository;
import com.gestobra.roles.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    public PermissionService(PermissionRepository permissionRepository, RoleRepository roleRepository) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public List<PermissionResponse> findAll() {
        return permissionRepository.findAll().stream()
                .map(RoleMapper::toPermissionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PermissionResponse> findByRole(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        return role.getPermissions().stream()
                .map(RoleMapper::toPermissionResponse)
                .toList();
    }

    @Transactional
    public RoleResponse updateRolePermissions(UUID roleId, Set<UUID> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        if (permissions.size() != permissionIds.size()) {
            throw new ResourceNotFoundException("One or more permissions were not found");
        }
        role.setPermissions(new HashSet<>(permissions));
        return RoleMapper.toResponse(roleRepository.save(role));
    }
}

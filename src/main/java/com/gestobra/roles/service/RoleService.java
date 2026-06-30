package com.gestobra.roles.service;

import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.roles.dto.RoleResponse;
import com.gestobra.roles.mapper.RoleMapper;
import com.gestobra.roles.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        return roleRepository.findAll().stream()
                .map(RoleMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleResponse findById(UUID id) {
        return roleRepository.findById(id)
                .map(RoleMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }
}

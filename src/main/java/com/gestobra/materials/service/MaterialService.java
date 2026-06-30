package com.gestobra.materials.service;

import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.dto.*;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.enums.StockStatus;
import com.gestobra.materials.mapper.MaterialMapper;
import com.gestobra.materials.repository.MaterialRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public MaterialService(MaterialRepository materialRepository,
                           InventoryMovementRepository inventoryMovementRepository) {
        this.materialRepository = materialRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    @Transactional(readOnly = true)
    public Page<MaterialResponse> findAll(String search,
                                          MaterialStatus status,
                                          String category,
                                          MaterialUnit unit,
                                          StockStatus stockStatus,
                                          Pageable pageable) {
        return materialRepository.search(normalizeSearch(search), status, normalizeOptional(category), unit, stockStatus, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public MaterialResponse findById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public List<LowStockMaterialResponse> lowStock() {
        return materialRepository.findLowStockMaterials().stream()
                .map(MaterialMapper::toLowStock)
                .toList();
    }

    @Transactional
    public MaterialResponse create(MaterialRequest request) {
        validateSkuAvailable(request.sku(), null);
        Material material = new Material();
        apply(material, request.sku(), request.name(), request.description(), request.category(), request.unit(),
                request.minimumStock(), request.referenceCost(), request.status());
        return toResponse(materialRepository.save(material));
    }

    @Transactional
    public MaterialResponse update(UUID id, MaterialUpdateRequest request) {
        Material material = findEntity(id);
        validateSkuAvailable(request.sku(), material.getId());
        apply(material, request.sku(), request.name(), request.description(), request.category(), request.unit(),
                request.minimumStock(), request.referenceCost(), request.status());
        return toResponse(materialRepository.save(material));
    }

    @Transactional
    public MaterialResponse updateStatus(UUID id, MaterialStatusUpdateRequest request) {
        Material material = findEntity(id);
        material.setStatus(request.status());
        return toResponse(materialRepository.save(material));
    }

    @Transactional
    public void softDelete(UUID id) {
        Material material = findEntity(id);
        material.setStatus(MaterialStatus.INACTIVE);
        materialRepository.save(material);
    }

    public Material findEntity(UUID id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
    }

    public MaterialResponse toResponse(Material material) {
        return MaterialMapper.toResponse(
                material,
                inventoryMovementRepository.findTopByMaterialIdOrderByCreatedAtDesc(material.getId()).orElse(null)
        );
    }

    private void apply(Material material,
                       String sku,
                       String name,
                       String description,
                       String category,
                       MaterialUnit unit,
                       java.math.BigDecimal minimumStock,
                       java.math.BigDecimal referenceCost,
                       MaterialStatus status) {
        material.setSku(sku.trim());
        material.setName(name.trim());
        material.setDescription(normalizeOptional(description));
        material.setCategory(normalizeOptional(category));
        material.setUnit(unit);
        material.setMinimumStock(minimumStock);
        material.setReferenceCost(referenceCost);
        material.setStatus(status == null ? MaterialStatus.ACTIVE : status);
    }

    private void validateSkuAvailable(String sku, UUID currentMaterialId) {
        boolean exists = materialRepository.existsBySkuIgnoreCase(sku.trim());
        if (!exists) {
            return;
        }
        if (currentMaterialId == null || !materialRepository.findById(currentMaterialId)
                .map(material -> sku.trim().equalsIgnoreCase(material.getSku()))
                .orElse(false)) {
            throw new ConflictException("Material SKU is already registered");
        }
    }

    private String normalizeSearch(String value) {
        return normalizeOptional(value);
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

package com.gestobra.inventory.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.inventory.dto.*;
import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.inventory.mapper.InventoryMovementMapper;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.StockStatus;
import com.gestobra.materials.mapper.MaterialMapper;
import com.gestobra.materials.repository.MaterialRepository;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.projects.service.ProjectService;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryMovementRepository movementRepository;
    private final MaterialRepository materialRepository;
    private final ProjectRepository projectRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProjectService projectService;

    public InventoryService(InventoryMovementRepository movementRepository,
                            MaterialRepository materialRepository,
                            ProjectRepository projectRepository,
                            PurchaseRepository purchaseRepository,
                            ProjectService projectService) {
        this.movementRepository = movementRepository;
        this.materialRepository = materialRepository;
        this.projectRepository = projectRepository;
        this.purchaseRepository = purchaseRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public Page<InventoryMovementResponse> findAll(String search,
                                                   UUID materialId,
                                                   UUID projectId,
                                                   UUID purchaseId,
                                                   InventoryMovementType type,
                                                   LocalDate dateFrom,
                                                   LocalDate dateTo,
                                                   Pageable pageable) {
        return movementRepository.search(normalizeOptional(search), materialId, projectId, purchaseId, type, dateFrom, dateTo, pageable)
                .map(InventoryMovementMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public InventoryMovementResponse findById(UUID id) {
        return movementRepository.findById(id)
                .map(InventoryMovementMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory movement not found"));
    }

    @Transactional
    public InventoryMovementResponse create(InventoryMovementRequest request, User createdBy, boolean privileged) {
        return InventoryMovementMapper.toResponse(register(
                request.materialId(),
                request.projectId(),
                request.purchaseId(),
                request.type(),
                request.quantity(),
                request.unitCost(),
                request.reason(),
                request.movementDate(),
                createdBy,
                privileged
        ));
    }

    @Transactional
    public InventoryMovementResponse registerIn(InventoryInRequest request, User createdBy, boolean privileged) {
        return InventoryMovementMapper.toResponse(register(
                request.materialId(), null, request.purchaseId(), InventoryMovementType.IN,
                request.quantity(), request.unitCost(), request.reason(), request.movementDate(), createdBy, privileged
        ));
    }

    @Transactional
    public InventoryMovementResponse registerOut(InventoryOutRequest request, User createdBy, boolean privileged) {
        return InventoryMovementMapper.toResponse(register(
                request.materialId(), request.projectId(), null, InventoryMovementType.OUT,
                request.quantity(), request.unitCost(), request.reason(), request.movementDate(), createdBy, privileged
        ));
    }

    @Transactional
    public InventoryMovementResponse registerReturn(InventoryReturnRequest request, User createdBy, boolean privileged) {
        return InventoryMovementMapper.toResponse(register(
                request.materialId(), request.projectId(), null, InventoryMovementType.RETURN,
                request.quantity(), request.unitCost(), request.reason(), request.movementDate(), createdBy, privileged
        ));
    }

    @Transactional
    public InventoryMovementResponse registerLoss(InventoryLossRequest request, User createdBy, boolean privileged) {
        return InventoryMovementMapper.toResponse(register(
                request.materialId(), null, null, InventoryMovementType.LOSS,
                request.quantity(), request.unitCost(), request.reason(), request.movementDate(), createdBy, privileged
        ));
    }

    @Transactional
    public InventoryMovementResponse registerAdjustment(InventoryAdjustmentRequest request, User createdBy, boolean privileged) {
        return InventoryMovementMapper.toResponse(register(
                request.materialId(), null, null, InventoryMovementType.ADJUSTMENT,
                request.quantity(), request.unitCost(), request.reason(), request.movementDate(), createdBy, privileged
        ));
    }

    @Transactional
    public InventoryMovement registerFromPurchase(Material material,
                                                  Purchase purchase,
                                                  BigDecimal quantity,
                                                  BigDecimal unitCost,
                                                  User createdBy) {
        return register(material.getId(), purchase.getProject() == null ? null : purchase.getProject().getId(), purchase.getId(),
                InventoryMovementType.IN, quantity, unitCost,
                "Purchase received: " + purchase.getPurchaseNumber(),
                purchase.getPurchaseDate(), createdBy, false);
    }

    @Transactional(readOnly = true)
    public MaterialKardexResponse kardex(UUID materialId) {
        Material material = findMaterial(materialId);
        List<InventoryMovementResponse> movements = movementRepository.findKardexByMaterialId(materialId).stream()
                .map(InventoryMovementMapper::toResponse)
                .toList();
        return new MaterialKardexResponse(
                MaterialMapper.toSummary(material),
                movements,
                material.getCurrentStock(),
                material.getMinimumStock(),
                MaterialMapper.stockStatus(material)
        );
    }

    @Transactional(readOnly = true)
    public InventorySummaryResponse summary() {
        List<Material> materials = materialRepository.findAll();
        long lowStock = materials.stream().filter(material -> MaterialMapper.stockStatus(material) == StockStatus.LOW_STOCK).count();
        long outOfStock = materials.stream().filter(material -> MaterialMapper.stockStatus(material) == StockStatus.OUT_OF_STOCK).count();
        BigDecimal totalValue = materials.stream()
                .map(material -> material.getCurrentStock().multiply(material.getReferenceCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<InventoryMovementResponse> recent = movementRepository.findRecent(PageRequest.of(0, 8)).stream()
                .map(InventoryMovementMapper::toResponse)
                .toList();
        List<StockAlertResponse> alerts = materialRepository.findLowStockMaterials().stream()
                .map(material -> new StockAlertResponse(
                        MaterialMapper.toSummary(material),
                        material.getMinimumStock(),
                        material.getMinimumStock().subtract(material.getCurrentStock()).max(BigDecimal.ZERO)
                ))
                .toList();
        return new InventorySummaryResponse(
                materials.size(),
                materialRepository.countByStatus(MaterialStatus.ACTIVE),
                lowStock,
                outOfStock,
                totalValue,
                recent,
                alerts
        );
    }

    private InventoryMovement register(UUID materialId,
                                       UUID projectId,
                                       UUID purchaseId,
                                       InventoryMovementType type,
                                       BigDecimal quantity,
                                       BigDecimal unitCost,
                                       String reason,
                                       LocalDate movementDate,
                                       User createdBy,
                                       boolean privileged) {
        Material material = findMaterial(materialId);
        ensureMaterialUsable(material, privileged);
        Project project = resolveProject(projectId, type, privileged);
        Purchase purchase = resolvePurchase(purchaseId);
        validateReason(type, reason);

        BigDecimal stockBefore = material.getCurrentStock();
        BigDecimal stockAfter = calculateStockAfter(stockBefore, quantity, type);
        if (stockAfter.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Inventory movement would produce negative stock");
        }

        material.setCurrentStock(stockAfter);
        InventoryMovement movement = new InventoryMovement();
        movement.setMaterial(material);
        movement.setProject(project);
        movement.setPurchase(purchase);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setUnitCost(unitCost);
        movement.setTotalCost(quantity.multiply(unitCost));
        movement.setReason(normalizeOptional(reason));
        movement.setMovementDate(movementDate);
        movement.setCreatedBy(createdBy);
        movement.setStockBefore(stockBefore);
        movement.setStockAfter(stockAfter);
        materialRepository.save(material);
        return movementRepository.save(movement);
    }

    private BigDecimal calculateStockAfter(BigDecimal stockBefore, BigDecimal quantity, InventoryMovementType type) {
        return switch (type) {
            case IN, RETURN -> stockBefore.add(quantity);
            case OUT, LOSS -> stockBefore.subtract(quantity);
            case ADJUSTMENT -> quantity;
        };
    }

    private Material findMaterial(UUID id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
    }

    private void ensureMaterialUsable(Material material, boolean privileged) {
        if (material.getStatus() != MaterialStatus.ACTIVE && !privileged) {
            throw new BusinessRuleException("Material is not active");
        }
    }

    private Project resolveProject(UUID projectId, InventoryMovementType type, boolean privileged) {
        if (projectId == null) {
            if (type == InventoryMovementType.OUT) {
                throw new BusinessRuleException("Project is required for inventory output movements");
            }
            return null;
        }
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        if (type == InventoryMovementType.OUT && !privileged) {
            projectService.ensureOperational(project);
        }
        return project;
    }

    private Purchase resolvePurchase(UUID purchaseId) {
        if (purchaseId == null) {
            return null;
        }
        return purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found"));
    }

    private void validateReason(InventoryMovementType type, String reason) {
        if ((type == InventoryMovementType.LOSS || type == InventoryMovementType.ADJUSTMENT)
                && (reason == null || reason.isBlank())) {
            throw new BusinessRuleException("Reason is required for " + type + " movements");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

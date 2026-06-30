package com.gestobra.purchases.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.inventory.service.InventoryService;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.service.MaterialService;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.dto.*;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.entity.PurchaseItem;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.mapper.PurchaseMapper;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.suppliers.entity.Supplier;
import com.gestobra.suppliers.enums.SupplierStatus;
import com.gestobra.suppliers.service.SupplierService;
import com.gestobra.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierService supplierService;
    private final ProjectRepository projectRepository;
    private final MaterialService materialService;
    private final InventoryService inventoryService;

    public PurchaseService(PurchaseRepository purchaseRepository,
                           SupplierService supplierService,
                           ProjectRepository projectRepository,
                           MaterialService materialService,
                           InventoryService inventoryService) {
        this.purchaseRepository = purchaseRepository;
        this.supplierService = supplierService;
        this.projectRepository = projectRepository;
        this.materialService = materialService;
        this.inventoryService = inventoryService;
    }

    @Transactional(readOnly = true)
    public Page<PurchaseResponse> findAll(String search,
                                          PurchaseStatus status,
                                          UUID supplierId,
                                          UUID projectId,
                                          LocalDate dateFrom,
                                          LocalDate dateTo,
                                          Pageable pageable) {
        return purchaseRepository.search(normalizeOptional(search), status, supplierId, projectId, dateFrom, dateTo, pageable)
                .map(PurchaseMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PurchaseResponse findById(UUID id) {
        return PurchaseMapper.toResponse(findEntity(id));
    }

    @Transactional
    public PurchaseResponse create(PurchaseRequest request, User createdBy, boolean privileged) {
        validatePurchaseNumberAvailable(request.purchaseNumber(), null);
        Purchase purchase = new Purchase();
        purchase.setCreatedBy(createdBy);
        apply(purchase, request.supplierId(), request.projectId(), request.purchaseNumber(), request.purchaseDate(),
                request.tax(), request.notes(), request.status(), request.items(), privileged);
        return PurchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseResponse update(UUID id, PurchaseUpdateRequest request, boolean privileged) {
        Purchase purchase = findEntity(id);
        if (purchase.getStatus() != PurchaseStatus.DRAFT) {
            throw new BusinessRuleException("Only draft purchases can be edited");
        }
        validatePurchaseNumberAvailable(request.purchaseNumber(), purchase.getId());
        apply(purchase, request.supplierId(), request.projectId(), request.purchaseNumber(), request.purchaseDate(),
                request.tax(), request.notes(), request.status(), request.items(), privileged);
        return PurchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseResponse updateStatus(UUID id, PurchaseStatusUpdateRequest request) {
        Purchase purchase = findEntity(id);
        if (purchase.getStatus() == PurchaseStatus.RECEIVED && request.status() == PurchaseStatus.CANCELLED) {
            throw new BusinessRuleException("Received purchases cannot be cancelled");
        }
        if (request.status() == PurchaseStatus.RECEIVED) {
            throw new BusinessRuleException("Use the receive endpoint to receive purchases");
        }
        if (purchase.getStatus() == PurchaseStatus.RECEIVED) {
            throw new BusinessRuleException("Received purchases cannot change status");
        }
        purchase.setStatus(request.status());
        return PurchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseResponse receive(UUID id, PurchaseReceiveRequest request, User receivedBy) {
        Purchase purchase = findEntity(id);
        if (purchase.getStatus() == PurchaseStatus.RECEIVED) {
            throw new BusinessRuleException("Purchase has already been received");
        }
        if (purchase.getStatus() == PurchaseStatus.CANCELLED) {
            throw new BusinessRuleException("Cancelled purchases cannot be received");
        }
        if (purchase.getStatus() != PurchaseStatus.ORDERED) {
            throw new BusinessRuleException("Only ordered purchases can be received");
        }

        for (PurchaseItem item : purchase.getItems()) {
            inventoryService.registerFromPurchase(item.getMaterial(), purchase, item.getQuantity(), item.getUnitCost(), receivedBy);
        }
        purchase.setStatus(PurchaseStatus.RECEIVED);
        purchase.setReceivedAt(LocalDateTime.now());
        purchase.setReceivedBy(receivedBy);
        if (request != null && request.notes() != null && !request.notes().isBlank()) {
            String notes = purchase.getNotes() == null ? "" : purchase.getNotes() + "\n";
            purchase.setNotes(notes + "Receiving note: " + request.notes().trim());
        }
        return PurchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public void cancel(UUID id) {
        Purchase purchase = findEntity(id);
        if (purchase.getStatus() == PurchaseStatus.RECEIVED) {
            throw new BusinessRuleException("Received purchases cannot be cancelled");
        }
        purchase.setStatus(PurchaseStatus.CANCELLED);
        purchaseRepository.save(purchase);
    }

    public Purchase findEntity(UUID id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found"));
    }

    private void apply(Purchase purchase,
                       UUID supplierId,
                       UUID projectId,
                       String purchaseNumber,
                       LocalDate purchaseDate,
                       BigDecimal tax,
                       String notes,
                       PurchaseStatus status,
                       java.util.List<PurchaseItemRequest> items,
                       boolean privileged) {
        Supplier supplier = supplierService.findEntity(supplierId);
        if (supplier.getStatus() != SupplierStatus.ACTIVE) {
            throw new BusinessRuleException("Inactive supplier cannot be used in new purchases");
        }
        Project project = resolveProject(projectId);
        PurchaseStatus effectiveStatus = status == null ? PurchaseStatus.DRAFT : status;
        if (effectiveStatus == PurchaseStatus.RECEIVED || effectiveStatus == PurchaseStatus.CANCELLED) {
            throw new BusinessRuleException("Purchases can only be created or edited as DRAFT or ORDERED");
        }

        purchase.setSupplier(supplier);
        purchase.setProject(project);
        purchase.setPurchaseNumber(purchaseNumber.trim());
        purchase.setPurchaseDate(purchaseDate);
        purchase.setTax(tax);
        purchase.setNotes(normalizeOptional(notes));
        purchase.setStatus(effectiveStatus);
        purchase.clearItems();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (PurchaseItemRequest itemRequest : items) {
            Material material = materialService.findEntity(itemRequest.materialId());
            if (material.getStatus() != MaterialStatus.ACTIVE && !privileged) {
                throw new BusinessRuleException("Inactive material cannot be used in purchases");
            }
            BigDecimal itemTotal = itemRequest.quantity().multiply(itemRequest.unitCost());
            PurchaseItem item = new PurchaseItem();
            item.setMaterial(material);
            item.setDescription(normalizeOptional(itemRequest.description()) == null ? material.getName() : itemRequest.description().trim());
            item.setQuantity(itemRequest.quantity());
            item.setUnitCost(itemRequest.unitCost());
            item.setTotal(itemTotal);
            purchase.addItem(item);
            subtotal = subtotal.add(itemTotal);
        }

        purchase.setSubtotal(subtotal);
        purchase.setTotal(subtotal.add(tax));
    }

    private Project resolveProject(UUID projectId) {
        if (projectId == null) {
            return null;
        }
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private void validatePurchaseNumberAvailable(String purchaseNumber, UUID currentPurchaseId) {
        boolean exists = purchaseRepository.existsByPurchaseNumberIgnoreCase(purchaseNumber.trim());
        if (!exists) {
            return;
        }
        if (currentPurchaseId == null || !purchaseRepository.findById(currentPurchaseId)
                .map(purchase -> purchaseNumber.trim().equalsIgnoreCase(purchase.getPurchaseNumber()))
                .orElse(false)) {
            throw new ConflictException("Purchase number is already registered");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

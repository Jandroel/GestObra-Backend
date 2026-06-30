package com.gestobra.suppliers.service;

import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.purchases.dto.PurchaseResponse;
import com.gestobra.purchases.mapper.PurchaseMapper;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.suppliers.dto.*;
import com.gestobra.suppliers.entity.Supplier;
import com.gestobra.suppliers.enums.SupplierStatus;
import com.gestobra.suppliers.mapper.SupplierMapper;
import com.gestobra.suppliers.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final PurchaseRepository purchaseRepository;

    public SupplierService(SupplierRepository supplierRepository, PurchaseRepository purchaseRepository) {
        this.supplierRepository = supplierRepository;
        this.purchaseRepository = purchaseRepository;
    }

    @Transactional(readOnly = true)
    public Page<SupplierResponse> findAll(String search, SupplierStatus status, Pageable pageable) {
        return supplierRepository.search(normalizeOptional(search), status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public SupplierResponse findById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        validateDocumentAvailable(request.documentNumber(), null);
        Supplier supplier = new Supplier();
        apply(supplier, request.name(), request.documentNumber(), request.email(), request.phone(),
                request.address(), request.contactName(), request.status());
        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse update(UUID id, SupplierUpdateRequest request) {
        Supplier supplier = findEntity(id);
        validateDocumentAvailable(request.documentNumber(), supplier.getId());
        apply(supplier, request.name(), request.documentNumber(), request.email(), request.phone(),
                request.address(), request.contactName(), request.status());
        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse updateStatus(UUID id, SupplierStatusUpdateRequest request) {
        Supplier supplier = findEntity(id);
        supplier.setStatus(request.status());
        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public void softDelete(UUID id) {
        Supplier supplier = findEntity(id);
        supplier.setStatus(SupplierStatus.INACTIVE);
        supplierRepository.save(supplier);
    }

    @Transactional(readOnly = true)
    public Page<PurchaseResponse> findPurchases(UUID supplierId, Pageable pageable) {
        findEntity(supplierId);
        return purchaseRepository.search(null, null, supplierId, null, null, null, pageable)
                .map(PurchaseMapper::toResponse);
    }

    public Supplier findEntity(UUID id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
    }

    public SupplierResponse toResponse(Supplier supplier) {
        LocalDate lastPurchaseDate = purchaseRepository.findTopBySupplierIdOrderByPurchaseDateDesc(supplier.getId())
                .map(purchase -> purchase.getPurchaseDate())
                .orElse(null);
        return SupplierMapper.toResponse(
                supplier,
                purchaseRepository.countBySupplierId(supplier.getId()),
                lastPurchaseDate
        );
    }

    private void apply(Supplier supplier,
                       String name,
                       String documentNumber,
                       String email,
                       String phone,
                       String address,
                       String contactName,
                       SupplierStatus status) {
        supplier.setName(name.trim());
        supplier.setDocumentNumber(normalizeOptional(documentNumber));
        supplier.setEmail(normalizeOptional(email));
        supplier.setPhone(normalizeOptional(phone));
        supplier.setAddress(normalizeOptional(address));
        supplier.setContactName(normalizeOptional(contactName));
        supplier.setStatus(status == null ? SupplierStatus.ACTIVE : status);
    }

    private void validateDocumentAvailable(String documentNumber, UUID currentSupplierId) {
        String normalized = normalizeOptional(documentNumber);
        if (normalized == null) {
            return;
        }
        boolean exists = supplierRepository.existsByDocumentNumberIgnoreCase(normalized);
        if (!exists) {
            return;
        }
        if (currentSupplierId == null || !supplierRepository.findById(currentSupplierId)
                .map(supplier -> normalized.equalsIgnoreCase(supplier.getDocumentNumber()))
                .orElse(false)) {
            throw new ConflictException("Supplier document number is already registered");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

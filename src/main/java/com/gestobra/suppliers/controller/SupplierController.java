package com.gestobra.suppliers.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.purchases.dto.PurchaseResponse;
import com.gestobra.suppliers.dto.*;
import com.gestobra.suppliers.enums.SupplierStatus;
import com.gestobra.suppliers.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<SupplierResponse>>> findAll(@RequestParam(required = false) String search,
                                                                               @RequestParam(required = false) SupplierStatus status,
                                                                               @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Suppliers retrieved successfully",
                PageResponse.from(supplierService.findAll(search, status, pageable))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<SupplierResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Supplier retrieved successfully", supplierService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<SupplierResponse>> create(@Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Supplier created successfully", supplierService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<SupplierResponse>> update(@PathVariable UUID id,
                                                                @Valid @RequestBody SupplierUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Supplier updated successfully", supplierService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<SupplierResponse>> updateStatus(@PathVariable UUID id,
                                                                      @Valid @RequestBody SupplierStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Supplier status updated successfully", supplierService.updateStatus(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        supplierService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Supplier disabled successfully", null));
    }

    @GetMapping("/{id}/purchases")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<PurchaseResponse>>> purchases(@PathVariable UUID id,
                                                                                 @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Supplier purchases retrieved successfully",
                PageResponse.from(supplierService.findPurchases(id, pageable))));
    }
}

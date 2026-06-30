package com.gestobra.purchases.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.purchases.dto.*;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.service.PurchaseService;
import com.gestobra.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<PurchaseResponse>>> findAll(@RequestParam(required = false) String search,
                                                                               @RequestParam(required = false) PurchaseStatus status,
                                                                               @RequestParam(required = false) UUID supplierId,
                                                                               @RequestParam(required = false) UUID projectId,
                                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
                                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
                                                                               @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Purchases retrieved successfully",
                PageResponse.from(purchaseService.findAll(search, status, supplierId, projectId, dateFrom, dateTo, pageable))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Purchase retrieved successfully", purchaseService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseResponse>> create(@AuthenticationPrincipal UserPrincipal principal,
                                                                @Valid @RequestBody PurchaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Purchase created successfully",
                        purchaseService.create(request, principal.getUser(), isAdmin(principal))));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseResponse>> update(@PathVariable UUID id,
                                                                @AuthenticationPrincipal UserPrincipal principal,
                                                                @Valid @RequestBody PurchaseUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Purchase updated successfully",
                purchaseService.update(id, request, isAdmin(principal))));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseResponse>> updateStatus(@PathVariable UUID id,
                                                                      @Valid @RequestBody PurchaseStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Purchase status updated successfully", purchaseService.updateStatus(id, request)));
    }

    @PatchMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseResponse>> receive(@PathVariable UUID id,
                                                                 @AuthenticationPrincipal UserPrincipal principal,
                                                                 @Valid @RequestBody PurchaseReceiveRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Purchase received successfully",
                purchaseService.receive(id, request, principal.getUser())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable UUID id) {
        purchaseService.cancel(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Purchase cancelled successfully", null));
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

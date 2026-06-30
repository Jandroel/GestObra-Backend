package com.gestobra.inventory.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.inventory.dto.*;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.inventory.service.InventoryService;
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
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/movements")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<InventoryMovementResponse>>> findMovements(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID materialId,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) UUID purchaseId,
            @RequestParam(required = false) InventoryMovementType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Inventory movements retrieved successfully",
                PageResponse.from(inventoryService.findAll(search, materialId, projectId, purchaseId, type, dateFrom, dateTo, pageable))));
    }

    @GetMapping("/movements/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> findMovement(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Inventory movement retrieved successfully", inventoryService.findById(id)));
    }

    @PostMapping("/movements")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> create(@AuthenticationPrincipal UserPrincipal principal,
                                                                         @Valid @RequestBody InventoryMovementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Inventory movement created successfully",
                        inventoryService.create(request, principal.getUser(), isAdmin(principal))));
    }

    @PostMapping("/movements/in")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> in(@AuthenticationPrincipal UserPrincipal principal,
                                                                     @Valid @RequestBody InventoryInRequest request) {
        return created(inventoryService.registerIn(request, principal.getUser(), isAdmin(principal)));
    }

    @PostMapping("/movements/out")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> out(@AuthenticationPrincipal UserPrincipal principal,
                                                                      @Valid @RequestBody InventoryOutRequest request) {
        return created(inventoryService.registerOut(request, principal.getUser(), isAdmin(principal)));
    }

    @PostMapping("/movements/return")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> stockReturn(@AuthenticationPrincipal UserPrincipal principal,
                                                                              @Valid @RequestBody InventoryReturnRequest request) {
        return created(inventoryService.registerReturn(request, principal.getUser(), isAdmin(principal)));
    }

    @PostMapping("/movements/loss")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> loss(@AuthenticationPrincipal UserPrincipal principal,
                                                                       @Valid @RequestBody InventoryLossRequest request) {
        return created(inventoryService.registerLoss(request, principal.getUser(), isAdmin(principal)));
    }

    @PostMapping("/movements/adjustment")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventoryMovementResponse>> adjustment(@AuthenticationPrincipal UserPrincipal principal,
                                                                             @Valid @RequestBody InventoryAdjustmentRequest request) {
        return created(inventoryService.registerAdjustment(request, principal.getUser(), isAdmin(principal)));
    }

    @GetMapping("/materials/{materialId}/kardex")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<MaterialKardexResponse>> kardex(@PathVariable UUID materialId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Material kardex retrieved successfully", inventoryService.kardex(materialId)));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<InventorySummaryResponse>> summary() {
        return ResponseEntity.ok(ApiResponse.success(200, "Inventory summary retrieved successfully", inventoryService.summary()));
    }

    private ResponseEntity<ApiResponse<InventoryMovementResponse>> created(InventoryMovementResponse response) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Inventory movement created successfully", response));
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

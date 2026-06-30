package com.gestobra.materials.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.materials.dto.*;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.enums.StockStatus;
import com.gestobra.materials.service.MaterialService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/materials")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<MaterialResponse>>> findAll(@RequestParam(required = false) String search,
                                                                               @RequestParam(required = false) MaterialStatus status,
                                                                               @RequestParam(required = false) String category,
                                                                               @RequestParam(required = false) MaterialUnit unit,
                                                                               @RequestParam(required = false) StockStatus stockStatus,
                                                                               @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Materials retrieved successfully",
                PageResponse.from(materialService.findAll(search, status, category, unit, stockStatus, pageable))));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<List<LowStockMaterialResponse>>> lowStock() {
        return ResponseEntity.ok(ApiResponse.success(200, "Low stock materials retrieved successfully", materialService.lowStock()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<MaterialResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Material retrieved successfully", materialService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<MaterialResponse>> create(@Valid @RequestBody MaterialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Material created successfully", materialService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<MaterialResponse>> update(@PathVariable UUID id,
                                                                @Valid @RequestBody MaterialUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Material updated successfully", materialService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<MaterialResponse>> updateStatus(@PathVariable UUID id,
                                                                      @Valid @RequestBody MaterialStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Material status updated successfully", materialService.updateStatus(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        materialService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Material disabled successfully", null));
    }
}

package com.gestobra.workers.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.projectworkers.dto.WorkerProjectHistoryResponse;
import com.gestobra.projectworkers.service.ProjectWorkerService;
import com.gestobra.workers.dto.*;
import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;
import com.gestobra.workers.service.WorkerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workers")
public class WorkerController {

    private final WorkerService workerService;
    private final ProjectWorkerService projectWorkerService;

    public WorkerController(WorkerService workerService, ProjectWorkerService projectWorkerService) {
        this.workerService = workerService;
        this.projectWorkerService = projectWorkerService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<WorkerResponse>>> findAll(@RequestParam(required = false) String search,
                                                                             @RequestParam(required = false) WorkerStatus status,
                                                                             @RequestParam(required = false) WorkerTrade trade,
                                                                             @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Workers retrieved successfully",
                PageResponse.from(workerService.findAll(search, status, trade, pageable))));
    }

    @GetMapping("/availability")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<WorkerAvailabilityResponse>>> availability(@RequestParam(required = false) String search,
                                                                                              @RequestParam(required = false) WorkerTrade trade,
                                                                                              @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Worker availability retrieved successfully",
                PageResponse.from(workerService.availability(search, trade, pageable))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<WorkerResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Worker retrieved successfully", workerService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<WorkerResponse>> create(@Valid @RequestBody WorkerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Worker created successfully", workerService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<WorkerResponse>> update(@PathVariable UUID id,
                                                              @Valid @RequestBody WorkerUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Worker updated successfully", workerService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<WorkerResponse>> updateStatus(@PathVariable UUID id,
                                                                    @Valid @RequestBody WorkerStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Worker status updated successfully", workerService.updateStatus(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        workerService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Worker disabled successfully", null));
    }

    @GetMapping("/{id}/projects")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<WorkerProjectHistoryResponse>>> findProjects(@PathVariable UUID id,
                                                                                                @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Worker project history retrieved successfully",
                PageResponse.from(projectWorkerService.findByWorker(id, pageable))));
    }
}

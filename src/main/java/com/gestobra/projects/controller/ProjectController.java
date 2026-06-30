package com.gestobra.projects.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.projects.dto.*;
import com.gestobra.projects.enums.ProjectPriority;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER','CLIENT')")
    public ResponseEntity<ApiResponse<PageResponse<ProjectResponse>>> findAll(@RequestParam(required = false) String search,
                                                                              @RequestParam(required = false) ProjectStatus status,
                                                                              @RequestParam(required = false) ProjectPriority priority,
                                                                              @RequestParam(required = false) UUID clientId,
                                                                              @RequestParam(required = false) UUID responsibleUserId,
                                                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
                                                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
                                                                              @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Projects retrieved successfully",
                PageResponse.from(projectService.findAll(search, status, priority, clientId, responsibleUserId, dateFrom, dateTo, pageable))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER','CLIENT')")
    public ResponseEntity<ApiResponse<ProjectResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project retrieved successfully", projectService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectResponse>> create(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Project created successfully", projectService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(@PathVariable UUID id,
                                                               @Valid @RequestBody ProjectUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project updated successfully", projectService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectResponse>> updateStatus(@PathVariable UUID id,
                                                                     @Valid @RequestBody ProjectStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project status updated successfully", projectService.updateStatus(id, request)));
    }

    @PatchMapping("/{id}/progress")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ProjectResponse>> updateProgress(@PathVariable UUID id,
                                                                       @Valid @RequestBody ProjectProgressUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project progress updated successfully", projectService.updateProgress(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        projectService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Project cancelled successfully", null));
    }

    @GetMapping("/{id}/summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER','CLIENT')")
    public ResponseEntity<ApiResponse<ProjectSummaryResponse>> summary(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project summary retrieved successfully", projectService.summary(id)));
    }
}

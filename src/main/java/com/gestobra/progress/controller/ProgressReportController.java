package com.gestobra.progress.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.progress.dto.*;
import com.gestobra.progress.enums.ProgressReportStatus;
import com.gestobra.progress.service.ProgressReportService;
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
@RequestMapping("/api/v1")
public class ProgressReportController {

    private final ProgressReportService progressReportService;

    public ProgressReportController(ProgressReportService progressReportService) {
        this.progressReportService = progressReportService;
    }

    @GetMapping("/projects/{projectId}/progress-reports")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<ProgressReportResponse>>> findByProject(
            @PathVariable UUID projectId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ProgressReportStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) UUID createdBy,
            @PageableDefault(size = 10, sort = "reportDate") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Progress reports retrieved successfully",
                PageResponse.from(progressReportService.findAll(search, projectId, status, dateFrom, dateTo, createdBy, pageable))));
    }

    @GetMapping("/progress-reports/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Progress report retrieved successfully", progressReportService.findById(id)));
    }

    @PostMapping("/projects/{projectId}/progress-reports")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> create(@PathVariable UUID projectId,
                                                                      @AuthenticationPrincipal UserPrincipal principal,
                                                                      @Valid @RequestBody ProgressReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Progress report created successfully",
                        progressReportService.create(projectId, request, principal.getUser(), isAdmin(principal))));
    }

    @PutMapping("/progress-reports/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> update(@PathVariable UUID id,
                                                                      @AuthenticationPrincipal UserPrincipal principal,
                                                                      @Valid @RequestBody ProgressReportUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Progress report updated successfully",
                progressReportService.update(id, request, isAdmin(principal))));
    }

    @PatchMapping("/progress-reports/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> updateStatus(@PathVariable UUID id,
                                                                            @Valid @RequestBody ProgressReportStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Progress report status updated successfully",
                progressReportService.updateStatus(id, request)));
    }

    @DeleteMapping("/progress-reports/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        progressReportService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Progress report deleted successfully", null));
    }

    @GetMapping("/projects/{projectId}/progress-timeline")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ProgressTimelineResponse>> timeline(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Progress timeline retrieved successfully", progressReportService.timeline(projectId)));
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

package com.gestobra.progress.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.progress.dto.ProgressEvidenceResponse;
import com.gestobra.progress.dto.ProgressEvidenceUploadResponse;
import com.gestobra.progress.service.ProgressEvidenceService;
import com.gestobra.security.UserPrincipal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ProgressEvidenceController {

    private final ProgressEvidenceService progressEvidenceService;

    public ProgressEvidenceController(ProgressEvidenceService progressEvidenceService) {
        this.progressEvidenceService = progressEvidenceService;
    }

    @PostMapping("/progress-reports/{id}/evidences")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ProgressEvidenceUploadResponse>> upload(@PathVariable UUID id,
                                                                              @AuthenticationPrincipal UserPrincipal principal,
                                                                              @RequestParam("file") MultipartFile file,
                                                                              @RequestParam(required = false) String caption) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Evidence uploaded successfully",
                        progressEvidenceService.upload(id, file, caption, principal.getUser())));
    }

    @GetMapping("/progress-reports/{id}/evidences")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<ProgressEvidenceResponse>>> byProgressReport(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Progress evidences retrieved successfully",
                progressEvidenceService.findByProgressReport(id)));
    }

    @GetMapping("/projects/{projectId}/evidences")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<ProgressEvidenceResponse>>> byProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project evidences retrieved successfully",
                progressEvidenceService.findByProject(projectId)));
    }

    @GetMapping("/evidences")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<ProgressEvidenceResponse>>> findAll(
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) UUID progressReportId,
            @RequestParam(required = false) String contentType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,
            @PageableDefault(size = 10, sort = "uploadedAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Evidences retrieved successfully",
                PageResponse.from(progressEvidenceService.findAll(projectId, progressReportId, contentType, dateFrom, dateTo, pageable))));
    }

    @GetMapping("/evidences/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ProgressEvidenceResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Evidence retrieved successfully", progressEvidenceService.findById(id)));
    }

    @DeleteMapping("/evidences/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        progressEvidenceService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Evidence deleted successfully", null));
    }
}

package com.gestobra.projectworkers.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.projectworkers.dto.ProjectWorkerFinishRequest;
import com.gestobra.projectworkers.dto.ProjectWorkerRequest;
import com.gestobra.projectworkers.dto.ProjectWorkerResponse;
import com.gestobra.projectworkers.dto.ProjectWorkerUpdateRequest;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.service.ProjectWorkerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ProjectWorkerController {

    private final ProjectWorkerService projectWorkerService;

    public ProjectWorkerController(ProjectWorkerService projectWorkerService) {
        this.projectWorkerService = projectWorkerService;
    }

    @GetMapping("/project-workers")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<ProjectWorkerResponse>>> findAll(@RequestParam(required = false) AssignmentStatus status,
                                                                                    @RequestParam(required = false) UUID workerId,
                                                                                    @RequestParam(required = false) UUID projectId,
                                                                                    @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project worker assignments retrieved successfully",
                PageResponse.from(projectWorkerService.findAll(status, workerId, projectId, pageable))));
    }

    @GetMapping("/projects/{projectId}/workers")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<ProjectWorkerResponse>>> findByProject(@PathVariable UUID projectId,
                                                                                          @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project workers retrieved successfully",
                PageResponse.from(projectWorkerService.findByProject(projectId, pageable))));
    }

    @PostMapping("/projects/{projectId}/workers")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectWorkerResponse>> assign(@PathVariable UUID projectId,
                                                                     @Valid @RequestBody ProjectWorkerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Worker assigned to project successfully", projectWorkerService.assign(projectId, request)));
    }

    @PutMapping("/projects/{projectId}/workers/{assignmentId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectWorkerResponse>> update(@PathVariable UUID projectId,
                                                                     @PathVariable UUID assignmentId,
                                                                     @Valid @RequestBody ProjectWorkerUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project worker assignment updated successfully",
                projectWorkerService.update(projectId, assignmentId, request)));
    }

    @PatchMapping("/projects/{projectId}/workers/{assignmentId}/finish")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectWorkerResponse>> finish(@PathVariable UUID projectId,
                                                                     @PathVariable UUID assignmentId,
                                                                     @Valid @RequestBody ProjectWorkerFinishRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project worker assignment finished successfully",
                projectWorkerService.finish(projectId, assignmentId, request)));
    }

    @DeleteMapping("/projects/{projectId}/workers/{assignmentId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable UUID projectId,
                                                    @PathVariable UUID assignmentId) {
        projectWorkerService.cancel(projectId, assignmentId);
        return ResponseEntity.ok(ApiResponse.success(200, "Project worker assignment cancelled successfully", null));
    }
}

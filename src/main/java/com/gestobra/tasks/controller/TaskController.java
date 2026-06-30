package com.gestobra.tasks.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.security.UserPrincipal;
import com.gestobra.tasks.dto.*;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import com.gestobra.tasks.service.TaskService;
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
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) UUID assignedToUserId,
            @RequestParam(required = false, name = "isCritical") Boolean critical,
            @RequestParam(required = false) Boolean overdue,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Tasks retrieved successfully",
                PageResponse.from(taskService.findAll(search, projectId, status, priority, assignedToUserId, critical, overdue, dateFrom, dateTo, pageable))));
    }

    @GetMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> byProject(
            @PathVariable UUID projectId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) UUID assignedToUserId,
            @RequestParam(required = false, name = "isCritical") Boolean critical,
            @RequestParam(required = false) Boolean overdue,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project tasks retrieved successfully",
                PageResponse.from(taskService.findAll(search, projectId, status, priority, assignedToUserId, critical, overdue, dateFrom, dateTo, pageable))));
    }

    @GetMapping("/tasks/overdue")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> overdue(@PageableDefault(size = 10, sort = "dueDate") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Overdue tasks retrieved successfully", PageResponse.from(taskService.overdue(pageable))));
    }

    @GetMapping("/tasks/critical-pending")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> criticalPending(@PageableDefault(size = 10, sort = "dueDate") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Critical pending tasks retrieved successfully", PageResponse.from(taskService.criticalPending(pageable))));
    }

    @GetMapping("/tasks/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<TaskResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Task retrieved successfully", taskService.findById(id)));
    }

    @PostMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<TaskResponse>> create(@PathVariable UUID projectId,
                                                            @AuthenticationPrincipal UserPrincipal principal,
                                                            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Task created successfully",
                        taskService.create(projectId, request, principal.getUser(), isAdmin(principal))));
    }

    @PutMapping("/tasks/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<TaskResponse>> update(@PathVariable UUID id,
                                                            @AuthenticationPrincipal UserPrincipal principal,
                                                            @Valid @RequestBody TaskUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Task updated successfully",
                taskService.update(id, request, isAdmin(principal))));
    }

    @PatchMapping("/tasks/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(@PathVariable UUID id,
                                                                  @Valid @RequestBody TaskStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Task status updated successfully", taskService.updateStatus(id, request)));
    }

    @PatchMapping("/tasks/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<TaskResponse>> assign(@PathVariable UUID id,
                                                            @RequestBody TaskAssignRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Task assignment updated successfully", taskService.assign(id, request)));
    }

    @DeleteMapping("/tasks/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        taskService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Task deleted successfully", null));
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

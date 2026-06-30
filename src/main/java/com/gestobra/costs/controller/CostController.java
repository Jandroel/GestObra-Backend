package com.gestobra.costs.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.costs.dto.*;
import com.gestobra.costs.enums.ExpenseCategory;
import com.gestobra.costs.service.ProjectCostService;
import com.gestobra.costs.service.ProjectExpenseService;
import com.gestobra.projects.enums.ProjectStatus;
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
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class CostController {

    private final ProjectCostService projectCostService;
    private final ProjectExpenseService projectExpenseService;

    public CostController(ProjectCostService projectCostService,
                          ProjectExpenseService projectExpenseService) {
        this.projectCostService = projectCostService;
        this.projectExpenseService = projectExpenseService;
    }

    @GetMapping("/costs/project-summaries")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<ProjectCostSummaryResponse>>> projectSummaries(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) UUID clientId,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project cost summaries retrieved successfully",
                PageResponse.from(projectCostService.projectSummaries(search, status, clientId, pageable))));
    }

    @GetMapping("/projects/{projectId}/costs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectCostBreakdownResponse>> costs(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project costs retrieved successfully", projectCostService.breakdown(projectId)));
    }

    @GetMapping("/projects/{projectId}/cost-summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectCostSummaryResponse>> summary(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project cost summary retrieved successfully", projectCostService.summary(projectId)));
    }

    @GetMapping("/projects/{projectId}/cost-breakdown")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectCostBreakdownResponse>> breakdown(@PathVariable UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project cost breakdown retrieved successfully", projectCostService.breakdown(projectId)));
    }

    @GetMapping("/costs/expenses")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<ProjectExpenseResponse>>> expenses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) ExpenseCategory category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) UUID createdBy,
            @PageableDefault(size = 10, sort = "expenseDate") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project expenses retrieved successfully",
                PageResponse.from(projectExpenseService.findAll(search, projectId, category, dateFrom, dateTo, createdBy, pageable))));
    }

    @GetMapping("/costs/expenses/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectExpenseResponse>> expense(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project expense retrieved successfully", projectExpenseService.findById(id)));
    }

    @PostMapping("/projects/{projectId}/expenses")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectExpenseResponse>> createExpense(@PathVariable UUID projectId,
                                                                             @AuthenticationPrincipal UserPrincipal principal,
                                                                             @Valid @RequestBody ProjectExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Project expense created successfully",
                        projectExpenseService.create(projectId, request, principal.getUser(), isAdmin(principal))));
    }

    @PutMapping("/costs/expenses/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ProjectExpenseResponse>> updateExpense(@PathVariable UUID id,
                                                                             @AuthenticationPrincipal UserPrincipal principal,
                                                                             @Valid @RequestBody ProjectExpenseUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project expense updated successfully",
                projectExpenseService.update(id, request, isAdmin(principal))));
    }

    @DeleteMapping("/costs/expenses/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable UUID id) {
        projectExpenseService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Project expense deactivated successfully", null));
    }

    @GetMapping("/costs/categories-summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<List<CostCategorySummaryResponse>>> categoriesSummary(
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(ApiResponse.success(200, "Cost categories summary retrieved successfully",
                projectCostService.additionalExpenseCategories(projectId, dateFrom, dateTo)));
    }

    @GetMapping("/costs/over-budget-projects")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<ProjectCostSummaryResponse>>> overBudgetProjects(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Over budget projects retrieved successfully",
                PageResponse.from(projectCostService.overBudgetProjects(pageable))));
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

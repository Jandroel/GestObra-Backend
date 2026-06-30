package com.gestobra.dashboard.controller;

import com.gestobra.common.response.ApiResponse;
import com.gestobra.dashboard.dto.*;
import com.gestobra.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> summary() {
        return ResponseEntity.ok(ApiResponse.success(200, "Dashboard summary retrieved successfully", dashboardService.summary()));
    }

    @GetMapping("/projects")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<ProjectStatusSummaryResponse>>> projects() {
        return ResponseEntity.ok(ApiResponse.success(200, "Dashboard project summary retrieved successfully", dashboardService.projectStatusSummary()));
    }

    @GetMapping("/costs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<DashboardCostSummaryResponse>> costs() {
        return ResponseEntity.ok(ApiResponse.success(200, "Dashboard cost summary retrieved successfully", dashboardService.costSummary()));
    }

    @GetMapping("/inventory-alerts")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryAlertResponse>>> inventoryAlerts() {
        return ResponseEntity.ok(ApiResponse.success(200, "Inventory alerts retrieved successfully", dashboardService.inventoryAlerts()));
    }

    @GetMapping("/task-alerts")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<TaskAlertResponse>>> taskAlerts() {
        return ResponseEntity.ok(ApiResponse.success(200, "Task alerts retrieved successfully", dashboardService.taskAlerts()));
    }

    @GetMapping("/recent-activity")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<List<RecentActivityResponse>>> recentActivity() {
        return ResponseEntity.ok(ApiResponse.success(200, "Recent activity retrieved successfully", dashboardService.recentActivity()));
    }
}

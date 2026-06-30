package com.gestobra.reports.controller;

import com.gestobra.common.response.ApiResponse;
import com.gestobra.reports.dto.*;
import com.gestobra.reports.service.ReportsService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportsController {

    private final ReportsService reportsService;

    public ReportsController(ReportsService reportsService) {
        this.reportsService = reportsService;
    }

    @GetMapping("/project-progress")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<ProjectProgressReportResponse>>> projectProgress(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project progress report generated successfully", reportsService.projectProgress(params.toFilter())));
    }

    @GetMapping("/project-costs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<List<ProjectCostsReportResponse>>> projectCosts(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project costs report generated successfully", reportsService.projectCosts(params.toFilter())));
    }

    @GetMapping("/material-usage")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<List<MaterialUsageReportResponse>>> materialUsage(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Material usage report generated successfully", reportsService.materialUsage(params.toFilter())));
    }

    @GetMapping("/purchases")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<List<PurchasesReportResponse>>> purchases(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Purchases report generated successfully", reportsService.purchases(params.toFilter())));
    }

    @GetMapping("/project-workers")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<ProjectWorkersReportResponse>>> projectWorkers(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project workers report generated successfully", reportsService.projectWorkers(params.toFilter())));
    }

    @GetMapping("/pending-tasks")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<PendingTasksReportResponse>>> pendingTasks(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Pending tasks report generated successfully", reportsService.pendingTasks(params.toFilter())));
    }

    @GetMapping("/daily-logs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<List<DailyLogsReportResponse>>> dailyLogs(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Daily logs report generated successfully", reportsService.dailyLogs(params.toFilter())));
    }

    @GetMapping("/inventory-stock")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryStockReportResponse>>> inventoryStock(ReportFilterParams params) {
        return ResponseEntity.ok(ApiResponse.success(200, "Inventory stock report generated successfully", reportsService.inventoryStock(params.toFilter())));
    }

    @PostMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ReportExportResponse>> export(@Valid @RequestBody ReportExportRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Report export prepared successfully", reportsService.export(request)));
    }

    public record ReportFilterParams(
            UUID projectId,
            UUID clientId,
            UUID supplierId,
            UUID materialId,
            UUID workerId,
            String status,
            String priority,
            String category,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            String format
    ) {
        ReportFilterRequest toFilter() {
            return new ReportFilterRequest(projectId, clientId, supplierId, materialId, workerId, status, priority, category, dateFrom, dateTo, format);
        }
    }
}

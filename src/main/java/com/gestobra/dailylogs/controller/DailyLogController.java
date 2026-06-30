package com.gestobra.dailylogs.controller;

import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.dailylogs.dto.*;
import com.gestobra.dailylogs.enums.WeatherType;
import com.gestobra.dailylogs.service.DailyLogService;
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
public class DailyLogController {

    private final DailyLogService dailyLogService;

    public DailyLogController(DailyLogService dailyLogService) {
        this.dailyLogService = dailyLogService;
    }

    @GetMapping("/projects/{projectId}/daily-logs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<DailyLogResponse>>> byProject(
            @PathVariable UUID projectId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) WeatherType weather,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) UUID createdBy,
            @PageableDefault(size = 10, sort = "logDate") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Project daily logs retrieved successfully",
                PageResponse.from(dailyLogService.findAll(search, projectId, weather, dateFrom, dateTo, createdBy, pageable))));
    }

    @GetMapping("/daily-logs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<DailyLogResponse>>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) WeatherType weather,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) UUID createdBy,
            @PageableDefault(size = 10, sort = "logDate") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Daily logs retrieved successfully",
                PageResponse.from(dailyLogService.findAll(search, projectId, weather, dateFrom, dateTo, createdBy, pageable))));
    }

    @GetMapping("/daily-logs/recent")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<DailyLogResponse>>> recent(@PageableDefault(size = 10, sort = "logDate") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Recent daily logs retrieved successfully", PageResponse.from(dailyLogService.recent(pageable))));
    }

    @GetMapping("/daily-logs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR','WAREHOUSE_MANAGER')")
    public ResponseEntity<ApiResponse<DailyLogResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Daily log retrieved successfully", dailyLogService.findById(id)));
    }

    @PostMapping("/projects/{projectId}/daily-logs")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<ApiResponse<DailyLogResponse>> create(@PathVariable UUID projectId,
                                                                @AuthenticationPrincipal UserPrincipal principal,
                                                                @Valid @RequestBody DailyLogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Daily log created successfully",
                        dailyLogService.create(projectId, request, principal.getUser(), isAdmin(principal))));
    }

    @PutMapping("/daily-logs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<ApiResponse<DailyLogResponse>> update(@PathVariable UUID id,
                                                                @AuthenticationPrincipal UserPrincipal principal,
                                                                @Valid @RequestBody DailyLogUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Daily log updated successfully",
                dailyLogService.update(id, request, isAdmin(principal))));
    }

    @DeleteMapping("/daily-logs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        dailyLogService.delete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Daily log deleted successfully", null));
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}

package com.gestobra.reports.dto;

import com.gestobra.projectworkers.enums.AssignmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ProjectWorkersReportResponse(
        UUID assignmentId,
        UUID projectId,
        String projectCode,
        String projectName,
        UUID workerId,
        String workerName,
        String roleOnProject,
        LocalDate startDate,
        LocalDate endDate,
        AssignmentStatus status,
        BigDecimal agreedDailyRate,
        BigDecimal estimatedLaborCost
) {
}

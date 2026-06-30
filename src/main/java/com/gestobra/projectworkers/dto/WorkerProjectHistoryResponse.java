package com.gestobra.projectworkers.dto;

import com.gestobra.projectworkers.enums.AssignmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record WorkerProjectHistoryResponse(
        UUID assignmentId,
        ProjectBriefResponse project,
        String roleOnProject,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal agreedDailyRate,
        AssignmentStatus status
) {
}

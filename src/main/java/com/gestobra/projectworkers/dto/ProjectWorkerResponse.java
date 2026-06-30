package com.gestobra.projectworkers.dto;

import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.workers.dto.WorkerSummaryResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectWorkerResponse(
        UUID id,
        ProjectBriefResponse project,
        WorkerSummaryResponse worker,
        String roleOnProject,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal agreedDailyRate,
        AssignmentStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

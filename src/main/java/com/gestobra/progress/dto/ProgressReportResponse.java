package com.gestobra.progress.dto;

import com.gestobra.common.dto.UserBriefResponse;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;
import com.gestobra.progress.enums.ProgressReportStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProgressReportResponse(
        UUID id,
        ProjectBriefResponse project,
        LocalDate reportDate,
        Integer percentage,
        String description,
        String observations,
        ProgressReportStatus status,
        UserBriefResponse createdBy,
        List<ProgressEvidenceResponse> evidences,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

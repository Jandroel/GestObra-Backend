package com.gestobra.reports.dto;

import com.gestobra.projects.enums.ProjectStatus;

import java.time.LocalDate;
import java.util.UUID;

public record ProjectProgressReportResponse(
        UUID projectId,
        String projectCode,
        String projectName,
        String clientName,
        ProjectStatus status,
        Integer progressPercentage,
        long reportCount,
        LocalDate latestReportDate
) {
}

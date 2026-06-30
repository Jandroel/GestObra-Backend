package com.gestobra.dashboard.dto;

import com.gestobra.projects.enums.ProjectStatus;

public record ProjectStatusSummaryResponse(
        ProjectStatus status,
        long count
) {
}

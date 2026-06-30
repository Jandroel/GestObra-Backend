package com.gestobra.projects.dto;

import com.gestobra.projects.enums.ProjectStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record ProjectSummaryResponse(
        UUID id,
        String code,
        String name,
        ProjectStatus status,
        Integer progressPercentage,
        BigDecimal estimatedBudget,
        BigDecimal actualCost,
        BigDecimal remainingBudget,
        long workerCount,
        long activeTasks,
        long overdueTasks
) {
}

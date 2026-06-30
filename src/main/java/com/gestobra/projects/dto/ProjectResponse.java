package com.gestobra.projects.dto;

import com.gestobra.clients.dto.ClientSummaryResponse;
import com.gestobra.projects.enums.ProjectPriority;
import com.gestobra.projects.enums.ProjectStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectResponse(
        UUID id,
        String code,
        String name,
        String description,
        String location,
        ClientSummaryResponse client,
        ResponsibleUserSummaryResponse responsibleUser,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal estimatedBudget,
        BigDecimal actualCost,
        Integer progressPercentage,
        ProjectStatus status,
        ProjectPriority priority,
        long workerCount,
        long activeTaskCount,
        long overdueTaskCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

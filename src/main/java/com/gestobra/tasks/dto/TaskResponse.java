package com.gestobra.tasks.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gestobra.common.dto.UserBriefResponse;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        ProjectBriefResponse project,
        String title,
        String description,
        UserBriefResponse assignedToUser,
        TaskPriority priority,
        TaskStatus status,
        LocalDate dueDate,
        @JsonProperty("isCritical")
        boolean isCritical,
        @JsonProperty("isOverdue")
        boolean isOverdue,
        UserBriefResponse createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime completedAt
) {
}

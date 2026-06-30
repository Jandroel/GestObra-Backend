package com.gestobra.tasks.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;

import java.time.LocalDate;
import java.util.UUID;

public record TaskSummaryResponse(
        UUID id,
        String title,
        TaskPriority priority,
        TaskStatus status,
        LocalDate dueDate,
        @JsonProperty("isCritical")
        boolean isCritical,
        @JsonProperty("isOverdue")
        boolean isOverdue
) {
}

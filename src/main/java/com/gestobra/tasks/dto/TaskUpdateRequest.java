package com.gestobra.tasks.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record TaskUpdateRequest(
        @NotBlank(message = "Task title is required")
        @Size(max = 180, message = "Task title must be at most 180 characters")
        String title,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        UUID assignedToUserId,

        @NotNull(message = "Priority is required")
        TaskPriority priority,

        @NotNull(message = "Status is required")
        TaskStatus status,

        LocalDate dueDate,

        @JsonProperty("isCritical")
        Boolean isCritical
) {
}

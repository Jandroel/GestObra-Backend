package com.gestobra.dashboard.dto;

import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;

import java.time.LocalDate;
import java.util.UUID;

public record TaskAlertResponse(
        UUID taskId,
        UUID projectId,
        String projectCode,
        String projectName,
        String title,
        TaskPriority priority,
        TaskStatus status,
        LocalDate dueDate,
        boolean critical,
        boolean overdue
) {
}

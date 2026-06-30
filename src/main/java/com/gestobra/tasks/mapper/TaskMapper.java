package com.gestobra.tasks.mapper;

import com.gestobra.common.mapper.UserBriefMapper;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;
import com.gestobra.tasks.dto.TaskResponse;
import com.gestobra.tasks.dto.TaskSummaryResponse;
import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskStatus;

import java.time.LocalDate;

public final class TaskMapper {

    private TaskMapper() {
    }

    public static TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                ProjectWorkerMapper.toProjectBrief(task.getProject()),
                task.getTitle(),
                task.getDescription(),
                UserBriefMapper.toBrief(task.getAssignedToUser()),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.isCritical(),
                isOverdue(task),
                UserBriefMapper.toBrief(task.getCreatedBy()),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                task.getCompletedAt()
        );
    }

    public static TaskSummaryResponse toSummary(Task task) {
        return new TaskSummaryResponse(
                task.getId(),
                task.getTitle(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.isCritical(),
                isOverdue(task)
        );
    }

    public static boolean isOverdue(Task task) {
        return task.getDueDate() != null
                && task.getDueDate().isBefore(LocalDate.now())
                && task.getStatus() != TaskStatus.DONE
                && task.getStatus() != TaskStatus.CANCELLED;
    }
}

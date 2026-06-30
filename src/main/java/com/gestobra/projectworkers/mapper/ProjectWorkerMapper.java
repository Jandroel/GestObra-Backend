package com.gestobra.projectworkers.mapper;

import com.gestobra.projectworkers.dto.ProjectBriefResponse;
import com.gestobra.projectworkers.dto.ProjectWorkerResponse;
import com.gestobra.projectworkers.dto.WorkerProjectHistoryResponse;
import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projects.entity.Project;
import com.gestobra.workers.mapper.WorkerMapper;

public final class ProjectWorkerMapper {

    private ProjectWorkerMapper() {
    }

    public static ProjectWorkerResponse toResponse(ProjectWorker assignment) {
        return new ProjectWorkerResponse(
                assignment.getId(),
                toProjectBrief(assignment.getProject()),
                WorkerMapper.toSummary(assignment.getWorker()),
                assignment.getRoleOnProject(),
                assignment.getStartDate(),
                assignment.getEndDate(),
                assignment.getAgreedDailyRate(),
                assignment.getStatus(),
                assignment.getCreatedAt(),
                assignment.getUpdatedAt()
        );
    }

    public static WorkerProjectHistoryResponse toWorkerHistory(ProjectWorker assignment) {
        return new WorkerProjectHistoryResponse(
                assignment.getId(),
                toProjectBrief(assignment.getProject()),
                assignment.getRoleOnProject(),
                assignment.getStartDate(),
                assignment.getEndDate(),
                assignment.getAgreedDailyRate(),
                assignment.getStatus()
        );
    }

    public static ProjectBriefResponse toProjectBrief(Project project) {
        return new ProjectBriefResponse(
                project.getId(),
                project.getCode(),
                project.getName(),
                project.getStatus()
        );
    }
}

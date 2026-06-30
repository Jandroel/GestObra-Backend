package com.gestobra.projectworkers.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.projectworkers.dto.*;
import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.service.ProjectService;
import com.gestobra.workers.entity.Worker;
import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.service.WorkerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class ProjectWorkerService {

    private final ProjectWorkerRepository projectWorkerRepository;
    private final ProjectService projectService;
    private final WorkerService workerService;

    public ProjectWorkerService(ProjectWorkerRepository projectWorkerRepository,
                                ProjectService projectService,
                                WorkerService workerService) {
        this.projectWorkerRepository = projectWorkerRepository;
        this.projectService = projectService;
        this.workerService = workerService;
    }

    @Transactional(readOnly = true)
    public Page<ProjectWorkerResponse> findAll(AssignmentStatus status, UUID workerId, UUID projectId, Pageable pageable) {
        return projectWorkerRepository.search(status, workerId, projectId, pageable)
                .map(ProjectWorkerMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProjectWorkerResponse> findByProject(UUID projectId, Pageable pageable) {
        projectService.findEntity(projectId);
        return projectWorkerRepository.findByProjectId(projectId, pageable)
                .map(ProjectWorkerMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<WorkerProjectHistoryResponse> findByWorker(UUID workerId, Pageable pageable) {
        workerService.findEntity(workerId);
        return projectWorkerRepository.findByWorkerId(workerId, pageable)
                .map(ProjectWorkerMapper::toWorkerHistory);
    }

    @Transactional
    public ProjectWorkerResponse assign(UUID projectId, ProjectWorkerRequest request) {
        Project project = projectService.findEntity(projectId);
        projectService.ensureOperational(project);
        Worker worker = workerService.findEntity(request.workerId());
        ensureWorkerCanBeAssigned(worker);
        validateDates(request.startDate(), request.endDate());

        if (projectWorkerRepository.existsByProjectIdAndWorkerIdAndStatus(projectId, worker.getId(), AssignmentStatus.ACTIVE)) {
            throw new ConflictException("Worker already has an active assignment in this project");
        }

        ProjectWorker assignment = new ProjectWorker();
        assignment.setProject(project);
        assignment.setWorker(worker);
        assignment.setRoleOnProject(request.roleOnProject().trim());
        assignment.setStartDate(request.startDate());
        assignment.setEndDate(request.endDate());
        assignment.setAgreedDailyRate(request.agreedDailyRate());
        assignment.setStatus(AssignmentStatus.ACTIVE);
        worker.setStatus(WorkerStatus.ASSIGNED);
        return ProjectWorkerMapper.toResponse(projectWorkerRepository.save(assignment));
    }

    @Transactional
    public ProjectWorkerResponse update(UUID projectId, UUID assignmentId, ProjectWorkerUpdateRequest request) {
        ProjectWorker assignment = findAssignmentForProject(projectId, assignmentId);
        validateDates(request.startDate(), request.endDate());
        assignment.setRoleOnProject(request.roleOnProject().trim());
        assignment.setStartDate(request.startDate());
        assignment.setEndDate(request.endDate());
        assignment.setAgreedDailyRate(request.agreedDailyRate());
        return ProjectWorkerMapper.toResponse(projectWorkerRepository.save(assignment));
    }

    @Transactional
    public ProjectWorkerResponse finish(UUID projectId, UUID assignmentId, ProjectWorkerFinishRequest request) {
        ProjectWorker assignment = findAssignmentForProject(projectId, assignmentId);
        if (request.endDate().isBefore(assignment.getStartDate())) {
            throw new BusinessRuleException("Assignment end date cannot be before start date");
        }
        assignment.setEndDate(request.endDate());
        assignment.setStatus(AssignmentStatus.FINISHED);
        ProjectWorker saved = projectWorkerRepository.save(assignment);
        refreshWorkerStatus(saved.getWorker());
        return ProjectWorkerMapper.toResponse(saved);
    }

    @Transactional
    public void cancel(UUID projectId, UUID assignmentId) {
        ProjectWorker assignment = findAssignmentForProject(projectId, assignmentId);
        assignment.setStatus(AssignmentStatus.CANCELLED);
        ProjectWorker saved = projectWorkerRepository.save(assignment);
        refreshWorkerStatus(saved.getWorker());
    }

    private ProjectWorker findAssignmentForProject(UUID projectId, UUID assignmentId) {
        ProjectWorker assignment = projectWorkerRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Project worker assignment not found"));
        if (!assignment.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException("Project worker assignment not found for project");
        }
        return assignment;
    }

    private void ensureWorkerCanBeAssigned(Worker worker) {
        if (worker.getStatus() == WorkerStatus.INACTIVE) {
            throw new BusinessRuleException("Cannot assign inactive worker");
        }
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessRuleException("Assignment end date cannot be before start date");
        }
    }

    private void refreshWorkerStatus(Worker worker) {
        long activeAssignments = projectWorkerRepository.countByWorkerIdAndStatus(worker.getId(), AssignmentStatus.ACTIVE);
        if (worker.getStatus() != WorkerStatus.INACTIVE && activeAssignments == 0) {
            worker.setStatus(WorkerStatus.AVAILABLE);
        }
    }
}

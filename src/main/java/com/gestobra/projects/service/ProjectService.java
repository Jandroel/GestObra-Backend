package com.gestobra.projects.service;

import com.gestobra.clients.entity.Client;
import com.gestobra.clients.enums.ClientStatus;
import com.gestobra.clients.repository.ClientRepository;
import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.dto.*;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectPriority;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.mapper.ProjectMapper;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.roles.entity.RoleName;
import com.gestobra.users.entity.User;
import com.gestobra.users.entity.UserStatus;
import com.gestobra.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final ProjectWorkerRepository projectWorkerRepository;

    public ProjectService(ProjectRepository projectRepository,
                          ClientRepository clientRepository,
                          UserRepository userRepository,
                          ProjectWorkerRepository projectWorkerRepository) {
        this.projectRepository = projectRepository;
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.projectWorkerRepository = projectWorkerRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> findAll(String search,
                                         ProjectStatus status,
                                         ProjectPriority priority,
                                         UUID clientId,
                                         UUID responsibleUserId,
                                         LocalDate dateFrom,
                                         LocalDate dateTo,
                                         Pageable pageable) {
        return projectRepository.search(normalizeSearch(search), status, priority, clientId, responsibleUserId, dateFrom, dateTo, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public ProjectSummaryResponse summary(UUID id) {
        Project project = findEntity(id);
        long workerCount = projectWorkerRepository.countByProjectIdAndStatus(project.getId(), AssignmentStatus.ACTIVE);
        return ProjectMapper.toSummary(project, workerCount, 0, 0);
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        validateCodeIsAvailable(request.code(), null);
        validateDates(request.startDate(), request.endDate());
        Client client = activeClient(request.clientId());
        User responsibleUser = resolveResponsibleUser(request.responsibleUserId());

        Project project = new Project();
        project.setCode(request.code().trim());
        project.setName(request.name().trim());
        project.setClient(client);
        project.setResponsibleUser(responsibleUser);
        apply(project, request.description(), request.location(), request.startDate(), request.endDate(),
                request.estimatedBudget(), request.progressPercentage(), request.status(), request.priority());
        validateStatus(project.getStatus(), project.getProgressPercentage());
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse update(UUID id, ProjectUpdateRequest request) {
        Project project = findEntity(id);
        validateCodeIsAvailable(request.code(), project.getId());
        validateDates(request.startDate(), request.endDate());
        Client client = activeClient(request.clientId());
        User responsibleUser = resolveResponsibleUser(request.responsibleUserId());

        project.setCode(request.code().trim());
        project.setName(request.name().trim());
        project.setClient(client);
        project.setResponsibleUser(responsibleUser);
        apply(project, request.description(), request.location(), request.startDate(), request.endDate(),
                request.estimatedBudget(), request.progressPercentage(), request.status(), request.priority());
        validateStatus(project.getStatus(), project.getProgressPercentage());
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateStatus(UUID id, ProjectStatusUpdateRequest request) {
        Project project = findEntity(id);
        validateStatus(request.status(), project.getProgressPercentage());
        project.setStatus(request.status());
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateProgress(UUID id, ProjectProgressUpdateRequest request) {
        Project project = findEntity(id);
        ensureOperational(project);
        project.setProgressPercentage(request.progressPercentage());
        if (request.progressPercentage() == 100) {
            project.setStatus(ProjectStatus.COMPLETED);
        }
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public void softDelete(UUID id) {
        Project project = findEntity(id);
        project.setStatus(ProjectStatus.CANCELLED);
        projectRepository.save(project);
    }

    public Project findEntity(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private void apply(Project project,
                       String description,
                       String location,
                       LocalDate startDate,
                       LocalDate endDate,
                       java.math.BigDecimal estimatedBudget,
                       Integer progressPercentage,
                       ProjectStatus status,
                       ProjectPriority priority) {
        project.setDescription(normalizeOptional(description));
        project.setLocation(normalizeOptional(location));
        project.setStartDate(startDate);
        project.setEndDate(endDate);
        project.setEstimatedBudget(estimatedBudget);
        project.setProgressPercentage(progressPercentage == null ? 0 : progressPercentage);
        project.setStatus(status == null ? ProjectStatus.PLANNED : status);
        project.setPriority(priority == null ? ProjectPriority.MEDIUM : priority);
    }

    private ProjectResponse toResponse(Project project) {
        return ProjectMapper.toResponse(
                project,
                projectWorkerRepository.countByProjectIdAndStatus(project.getId(), AssignmentStatus.ACTIVE),
                0,
                0
        );
    }

    private void validateCodeIsAvailable(String code, UUID currentProjectId) {
        boolean exists = projectRepository.existsByCodeIgnoreCase(code.trim());
        if (!exists) {
            return;
        }
        if (currentProjectId == null || !projectRepository.findById(currentProjectId)
                .map(project -> code.trim().equalsIgnoreCase(project.getCode()))
                .orElse(false)) {
            throw new ConflictException("Project code is already registered");
        }
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessRuleException("Project end date cannot be before start date");
        }
    }

    private void validateStatus(ProjectStatus status, Integer progressPercentage) {
        if (status == ProjectStatus.COMPLETED && progressPercentage != 100) {
            throw new BusinessRuleException("Completed projects must have 100% progress");
        }
    }

    private Client activeClient(UUID clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        if (client.getStatus() != ClientStatus.ACTIVE) {
            throw new BusinessRuleException("Cannot create or update project for an inactive client");
        }
        return client;
    }

    private User resolveResponsibleUser(UUID userId) {
        if (userId == null) {
            return null;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Responsible user not found"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException("Responsible user must be active");
        }
        Set<RoleName> allowedRoles = Set.of(RoleName.ADMIN, RoleName.MANAGER);
        boolean allowed = user.getRoles().stream().anyMatch(role -> allowedRoles.contains(role.getName()));
        if (!allowed) {
            throw new BusinessRuleException("Responsible user must have ADMIN or MANAGER role");
        }
        return user;
    }

    public void ensureOperational(Project project) {
        if (project.getStatus() == ProjectStatus.CANCELLED || project.getStatus() == ProjectStatus.COMPLETED) {
            throw new BusinessRuleException("Project does not allow operational changes in its current status");
        }
    }

    private String normalizeSearch(String value) {
        String normalized = normalizeOptional(value);
        return normalized == null ? null : normalized;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

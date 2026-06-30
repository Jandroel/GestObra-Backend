package com.gestobra.tasks.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.tasks.dto.*;
import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import com.gestobra.tasks.mapper.TaskMapper;
import com.gestobra.tasks.repository.TaskRepository;
import com.gestobra.users.entity.User;
import com.gestobra.users.entity.UserStatus;
import com.gestobra.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
                       ProjectRepository projectRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> findAll(String search,
                                      UUID projectId,
                                      TaskStatus status,
                                      TaskPriority priority,
                                      UUID assignedToUserId,
                                      Boolean critical,
                                      Boolean overdue,
                                      LocalDate dateFrom,
                                      LocalDate dateTo,
                                      Pageable pageable) {
        return taskRepository.search(normalizeOptional(search), projectId, status, priority, assignedToUserId, critical, overdue, dateFrom, dateTo, pageable)
                .map(TaskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(UUID id) {
        return TaskMapper.toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> overdue(Pageable pageable) {
        return taskRepository.findOverdue(pageable).map(TaskMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> criticalPending(Pageable pageable) {
        return taskRepository.findCriticalPending(pageable).map(TaskMapper::toResponse);
    }

    @Transactional
    public TaskResponse create(UUID projectId, TaskRequest request, User createdBy, boolean admin) {
        Project project = findProject(projectId);
        ensureProjectAcceptsTasks(project, admin);
        Task task = new Task();
        task.setProject(project);
        task.setCreatedBy(createdBy);
        apply(task, request.title(), request.description(), request.assignedToUserId(), request.priority(),
                request.status(), request.dueDate(), request.isCritical());
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(UUID id, TaskUpdateRequest request, boolean admin) {
        Task task = findEntity(id);
        ensureProjectAcceptsTasks(task.getProject(), admin);
        apply(task, request.title(), request.description(), request.assignedToUserId(), request.priority(),
                request.status(), request.dueDate(), request.isCritical());
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(UUID id, TaskStatusUpdateRequest request) {
        Task task = findEntity(id);
        setStatus(task, request.status());
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse assign(UUID id, TaskAssignRequest request) {
        Task task = findEntity(id);
        task.setAssignedToUser(resolveActiveUser(request.assignedToUserId()));
        return TaskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(UUID id) {
        taskRepository.delete(findEntity(id));
    }

    public Task findEntity(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private void apply(Task task,
                       String title,
                       String description,
                       UUID assignedToUserId,
                       TaskPriority priority,
                       TaskStatus status,
                       LocalDate dueDate,
                       Boolean critical) {
        task.setTitle(title.trim());
        task.setDescription(normalizeOptional(description));
        task.setAssignedToUser(resolveActiveUser(assignedToUserId));
        task.setPriority(priority);
        setStatus(task, status);
        task.setDueDate(dueDate);
        task.setCritical(Boolean.TRUE.equals(critical) || priority == TaskPriority.CRITICAL);
    }

    private void setStatus(Task task, TaskStatus status) {
        task.setStatus(status);
        if (status == TaskStatus.DONE) {
            if (task.getCompletedAt() == null) {
                task.setCompletedAt(LocalDateTime.now());
            }
        } else {
            task.setCompletedAt(null);
        }
    }

    private Project findProject(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private User resolveActiveUser(UUID userId) {
        if (userId == null) {
            return null;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessRuleException("Assigned user must be active");
        }
        return user;
    }

    private void ensureProjectAcceptsTasks(Project project, boolean admin) {
        if (!admin && (project.getStatus() == ProjectStatus.COMPLETED || project.getStatus() == ProjectStatus.CANCELLED)) {
            throw new BusinessRuleException("Project does not allow task changes in its current status");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

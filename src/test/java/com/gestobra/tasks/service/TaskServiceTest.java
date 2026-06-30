package com.gestobra.tasks.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.tasks.dto.TaskRequest;
import com.gestobra.tasks.dto.TaskStatusUpdateRequest;
import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import com.gestobra.tasks.mapper.TaskMapper;
import com.gestobra.tasks.repository.TaskRepository;
import com.gestobra.users.entity.User;
import com.gestobra.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository taskRepository;

    @Mock
    ProjectRepository projectRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    TaskService taskService;

    @Test
    void shouldCreateValidTask() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.IN_PROGRESS)));
        when(taskRepository.save(any())).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(UUID.randomUUID());
            return task;
        });

        var response = taskService.create(projectId, request(TaskPriority.HIGH, false), user(), false);

        assertThat(response.title()).isEqualTo("Install electrical board");
        assertThat(response.priority()).isEqualTo(TaskPriority.HIGH);
        assertThat(response.isCritical()).isFalse();
    }

    @Test
    void shouldSetCompletedAtWhenDone() {
        UUID taskId = UUID.randomUUID();
        Task task = task(taskId, TaskStatus.IN_PROGRESS);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        var response = taskService.updateStatus(taskId, new TaskStatusUpdateRequest(TaskStatus.DONE));

        assertThat(response.status()).isEqualTo(TaskStatus.DONE);
        assertThat(response.completedAt()).isNotNull();
    }

    @Test
    void shouldDetectOverdueTask() {
        Task task = task(UUID.randomUUID(), TaskStatus.TODO);
        task.setDueDate(LocalDate.now().minusDays(1));

        assertThat(TaskMapper.isOverdue(task)).isTrue();
    }

    @Test
    void shouldBlockTaskOnCompletedProject() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.COMPLETED)));

        assertThatThrownBy(() -> taskService.create(projectId, request(TaskPriority.CRITICAL, true), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Project does not allow task changes in its current status");
    }

    private TaskRequest request(TaskPriority priority, boolean critical) {
        return new TaskRequest(
                "Install electrical board",
                "Install and test main electrical board",
                null,
                priority,
                TaskStatus.TODO,
                LocalDate.now().plusDays(3),
                critical
        );
    }

    private Task task(UUID id, TaskStatus status) {
        Task task = new Task();
        task.setId(id);
        task.setProject(project(UUID.randomUUID(), ProjectStatus.IN_PROGRESS));
        task.setTitle("Install electrical board");
        task.setPriority(TaskPriority.HIGH);
        task.setStatus(status);
        return task;
    }

    private Project project(UUID id, ProjectStatus status) {
        Project project = new Project();
        project.setId(id);
        project.setCode("PRJ-TEST");
        project.setName("Demo project");
        project.setStatus(status);
        return project;
    }

    private User user() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("Supervisor");
        user.setLastName("Demo");
        user.setEmail("supervisor@gestobra.demo");
        return user;
    }
}

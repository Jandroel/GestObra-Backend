package com.gestobra.projects.service;

import com.gestobra.clients.entity.Client;
import com.gestobra.clients.enums.ClientStatus;
import com.gestobra.clients.repository.ClientRepository;
import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.dto.ProjectRequest;
import com.gestobra.projects.dto.ProjectStatusUpdateRequest;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectPriority;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.roles.entity.Role;
import com.gestobra.roles.entity.RoleName;
import com.gestobra.users.entity.User;
import com.gestobra.users.entity.UserStatus;
import com.gestobra.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    ProjectRepository projectRepository;

    @Mock
    ClientRepository clientRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    ProjectWorkerRepository projectWorkerRepository;

    @InjectMocks
    ProjectService projectService;

    @Test
    void shouldCreateValidProject() {
        UUID clientId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(projectRepository.existsByCodeIgnoreCase("PRJ-1")).thenReturn(false);
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client(clientId, ClientStatus.ACTIVE)));
        when(userRepository.findById(userId)).thenReturn(Optional.of(manager(userId)));
        when(projectRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = projectService.create(request(clientId, userId));

        assertThat(response.code()).isEqualTo("PRJ-1");
        assertThat(response.status()).isEqualTo(ProjectStatus.PLANNED);
    }

    @Test
    void shouldBlockDuplicatedCode() {
        UUID clientId = UUID.randomUUID();
        when(projectRepository.existsByCodeIgnoreCase("PRJ-1")).thenReturn(true);

        assertThatThrownBy(() -> projectService.create(request(clientId, null)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Project code is already registered");
    }

    @Test
    void shouldRejectInactiveClient() {
        UUID clientId = UUID.randomUUID();
        when(projectRepository.existsByCodeIgnoreCase("PRJ-1")).thenReturn(false);
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(client(clientId, ClientStatus.INACTIVE)));

        assertThatThrownBy(() -> projectService.create(request(clientId, null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Cannot create or update project for an inactive client");
    }

    @Test
    void shouldRejectCompletedProjectWithoutFullProgress() {
        UUID projectId = UUID.randomUUID();
        Project project = new Project();
        project.setId(projectId);
        project.setCode("PRJ-1");
        project.setName("Demo");
        project.setProgressPercentage(80);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.updateStatus(projectId, new ProjectStatusUpdateRequest(ProjectStatus.COMPLETED)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Completed projects must have 100% progress");
    }

    @Test
    void shouldRejectInvalidDates() {
        UUID clientId = UUID.randomUUID();
        ProjectRequest invalid = new ProjectRequest(
                "PRJ-1",
                "Demo",
                null,
                null,
                clientId,
                null,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 7, 1),
                BigDecimal.TEN,
                0,
                ProjectStatus.PLANNED,
                ProjectPriority.MEDIUM
        );
        when(projectRepository.existsByCodeIgnoreCase("PRJ-1")).thenReturn(false);

        assertThatThrownBy(() -> projectService.create(invalid))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Project end date cannot be before start date");
    }

    private ProjectRequest request(UUID clientId, UUID userId) {
        return new ProjectRequest(
                "PRJ-1",
                "Demo project",
                "Description",
                "Lima",
                clientId,
                userId,
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 8, 1),
                BigDecimal.valueOf(50000),
                0,
                ProjectStatus.PLANNED,
                ProjectPriority.MEDIUM
        );
    }

    private Client client(UUID id, ClientStatus status) {
        Client client = new Client();
        client.setId(id);
        client.setName("Client");
        client.setStatus(status);
        return client;
    }

    private User manager(UUID id) {
        Role role = new Role();
        role.setName(RoleName.MANAGER);
        role.setDescription("Manager");
        User user = new User();
        user.setId(id);
        user.setFirstName("Miguel");
        user.setLastName("Herrera");
        user.setEmail("manager@gestobra.demo");
        user.setPasswordHash("hash");
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(role));
        return user;
    }
}

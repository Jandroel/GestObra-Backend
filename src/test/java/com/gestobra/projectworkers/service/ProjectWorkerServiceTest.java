package com.gestobra.projectworkers.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.projectworkers.dto.ProjectWorkerFinishRequest;
import com.gestobra.projectworkers.dto.ProjectWorkerRequest;
import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.service.ProjectService;
import com.gestobra.workers.entity.Worker;
import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;
import com.gestobra.workers.service.WorkerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectWorkerServiceTest {

    @Mock
    ProjectWorkerRepository projectWorkerRepository;

    @Mock
    ProjectService projectService;

    @Mock
    WorkerService workerService;

    @InjectMocks
    ProjectWorkerService projectWorkerService;

    @Test
    void shouldAssignWorkerToProject() {
        UUID projectId = UUID.randomUUID();
        UUID workerId = UUID.randomUUID();
        Project project = project(projectId, ProjectStatus.IN_PROGRESS);
        Worker worker = worker(workerId, WorkerStatus.AVAILABLE);
        when(projectService.findEntity(projectId)).thenReturn(project);
        when(workerService.findEntity(workerId)).thenReturn(worker);
        when(projectWorkerRepository.existsByProjectIdAndWorkerIdAndStatus(projectId, workerId, AssignmentStatus.ACTIVE)).thenReturn(false);
        when(projectWorkerRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = projectWorkerService.assign(projectId, request(workerId));

        assertThat(response.worker().id()).isEqualTo(workerId);
        assertThat(response.status()).isEqualTo(AssignmentStatus.ACTIVE);
        assertThat(worker.getStatus()).isEqualTo(WorkerStatus.ASSIGNED);
    }

    @Test
    void shouldBlockInactiveWorkerAssignment() {
        UUID projectId = UUID.randomUUID();
        UUID workerId = UUID.randomUUID();
        when(projectService.findEntity(projectId)).thenReturn(project(projectId, ProjectStatus.IN_PROGRESS));
        when(workerService.findEntity(workerId)).thenReturn(worker(workerId, WorkerStatus.INACTIVE));

        assertThatThrownBy(() -> projectWorkerService.assign(projectId, request(workerId)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Cannot assign inactive worker");
    }

    @Test
    void shouldBlockDuplicatedActiveAssignment() {
        UUID projectId = UUID.randomUUID();
        UUID workerId = UUID.randomUUID();
        when(projectService.findEntity(projectId)).thenReturn(project(projectId, ProjectStatus.IN_PROGRESS));
        when(workerService.findEntity(workerId)).thenReturn(worker(workerId, WorkerStatus.AVAILABLE));
        when(projectWorkerRepository.existsByProjectIdAndWorkerIdAndStatus(projectId, workerId, AssignmentStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> projectWorkerService.assign(projectId, request(workerId)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Worker already has an active assignment in this project");
    }

    @Test
    void shouldFinishAssignment() {
        UUID projectId = UUID.randomUUID();
        UUID workerId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        ProjectWorker assignment = new ProjectWorker();
        assignment.setId(assignmentId);
        assignment.setProject(project(projectId, ProjectStatus.IN_PROGRESS));
        assignment.setWorker(worker(workerId, WorkerStatus.ASSIGNED));
        assignment.setRoleOnProject("Site lead");
        assignment.setStartDate(LocalDate.of(2026, 7, 1));
        assignment.setAgreedDailyRate(BigDecimal.valueOf(180));
        assignment.setStatus(AssignmentStatus.ACTIVE);
        when(projectWorkerRepository.findById(assignmentId)).thenReturn(java.util.Optional.of(assignment));
        when(projectWorkerRepository.save(assignment)).thenReturn(assignment);

        var response = projectWorkerService.finish(projectId, assignmentId, new ProjectWorkerFinishRequest(LocalDate.of(2026, 7, 31)));

        assertThat(response.status()).isEqualTo(AssignmentStatus.FINISHED);
        assertThat(response.endDate()).isEqualTo(LocalDate.of(2026, 7, 31));
    }

    private ProjectWorkerRequest request(UUID workerId) {
        return new ProjectWorkerRequest(
                workerId,
                "Site lead",
                LocalDate.of(2026, 7, 1),
                null,
                BigDecimal.valueOf(180)
        );
    }

    private Project project(UUID id, ProjectStatus status) {
        Project project = new Project();
        project.setId(id);
        project.setCode("PRJ-1");
        project.setName("Demo project");
        project.setStatus(status);
        project.setProgressPercentage(40);
        return project;
    }

    private Worker worker(UUID id, WorkerStatus status) {
        Worker worker = new Worker();
        worker.setId(id);
        worker.setFirstName("Pedro");
        worker.setLastName("Castillo");
        worker.setDocumentNumber("W-1001");
        worker.setTrade(WorkerTrade.MASTER_BUILDER);
        worker.setDailyRate(BigDecimal.valueOf(180));
        worker.setStatus(status);
        return worker;
    }
}

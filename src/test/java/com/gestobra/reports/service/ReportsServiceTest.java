package com.gestobra.reports.service;

import com.gestobra.costs.service.ProjectCostService;
import com.gestobra.dailylogs.repository.DailyLogRepository;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.repository.MaterialRepository;
import com.gestobra.progress.repository.ProgressReportRepository;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.reports.dto.ReportExportRequest;
import com.gestobra.reports.dto.ReportFilterRequest;
import com.gestobra.reports.enums.ReportExportStatus;
import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import com.gestobra.tasks.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportsServiceTest {

    @Mock
    ProjectRepository projectRepository;

    @Mock
    ProjectCostService projectCostService;

    @Mock
    ProgressReportRepository progressReportRepository;

    @Mock
    InventoryMovementRepository inventoryMovementRepository;

    @Mock
    PurchaseRepository purchaseRepository;

    @Mock
    ProjectWorkerRepository projectWorkerRepository;

    @Mock
    TaskRepository taskRepository;

    @Mock
    DailyLogRepository dailyLogRepository;

    @Mock
    MaterialRepository materialRepository;

    @InjectMocks
    ReportsService reportsService;

    @Test
    void shouldPrepareExportResponse() {
        var response = reportsService.export(new ReportExportRequest(
                "project-costs",
                "CSV",
                new ReportFilterRequest(null, null, null, null, null, null, null, null, null, null, null)
        ));

        assertThat(response.status()).isEqualTo(ReportExportStatus.PREPARED);
        assertThat(response.fileUrl()).isNull();
    }

    @Test
    void shouldExcludeDoneAndCancelledTasksFromPendingReport() {
        UUID projectId = UUID.randomUUID();
        when(taskRepository.search(isNull(), eq(projectId), isNull(), eq(TaskPriority.CRITICAL), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(
                        task(projectId, TaskStatus.TODO),
                        task(projectId, TaskStatus.DONE),
                        task(projectId, TaskStatus.CANCELLED)
                )));

        var response = reportsService.pendingTasks(new ReportFilterRequest(
                projectId,
                null,
                null,
                null,
                null,
                null,
                "CRITICAL",
                null,
                null,
                null,
                null
        ));

        assertThat(response).hasSize(1);
        assertThat(response.get(0).status()).isEqualTo(TaskStatus.TODO);
        assertThat(response.get(0).critical()).isTrue();
    }

    private Task task(UUID projectId, TaskStatus status) {
        Project project = new Project();
        project.setId(projectId);
        project.setCode("PRJ-1");
        project.setName("Demo project");
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setProject(project);
        task.setTitle("Critical task");
        task.setPriority(TaskPriority.CRITICAL);
        task.setStatus(status);
        task.setDueDate(LocalDate.now().minusDays(1));
        task.setCritical(true);
        return task;
    }
}

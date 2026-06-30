package com.gestobra.progress.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.progress.dto.ProgressReportRequest;
import com.gestobra.progress.entity.ProgressReport;
import com.gestobra.progress.enums.ProgressReportStatus;
import com.gestobra.progress.repository.ProgressEvidenceRepository;
import com.gestobra.progress.repository.ProgressReportRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.users.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressReportServiceTest {

    @Mock
    ProgressReportRepository progressReportRepository;

    @Mock
    ProgressEvidenceRepository evidenceRepository;

    @Mock
    ProjectRepository projectRepository;

    @InjectMocks
    ProgressReportService progressReportService;

    @Test
    void shouldCreateValidProgressReportAndUpdateProjectProgress() {
        UUID projectId = UUID.randomUUID();
        Project project = project(projectId, ProjectStatus.IN_PROGRESS, 40);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(progressReportRepository.save(any())).thenAnswer(invocation -> {
            ProgressReport report = invocation.getArgument(0);
            report.setId(UUID.randomUUID());
            return report;
        });
        when(evidenceRepository.findByProgressReportIdOrderByUploadedAtDesc(any())).thenReturn(List.of());

        var response = progressReportService.create(projectId, request(62), user(), false);

        assertThat(response.percentage()).isEqualTo(62);
        assertThat(project.getProgressPercentage()).isEqualTo(62);
    }

    @Test
    void shouldBlockPercentageGreaterThan100() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.IN_PROGRESS, 40)));

        assertThatThrownBy(() -> progressReportService.create(projectId, request(101), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Progress percentage must be between 0 and 100");
    }

    @Test
    void shouldBlockProgressRollbackForNonAdmin() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.IN_PROGRESS, 62)));

        assertThatThrownBy(() -> progressReportService.create(projectId, request(38), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Progress report cannot reduce current project progress");
    }

    @Test
    void shouldBlockProgressOnCancelledProject() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.CANCELLED, 20)));

        assertThatThrownBy(() -> progressReportService.create(projectId, request(30), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Project does not allow progress changes in its current status");
    }

    private ProgressReportRequest request(int percentage) {
        return new ProgressReportRequest(
                LocalDate.of(2026, 6, 20),
                percentage,
                "Progress description",
                "Progress observations",
                ProgressReportStatus.SUBMITTED
        );
    }

    private Project project(UUID id, ProjectStatus status, int progress) {
        Project project = new Project();
        project.setId(id);
        project.setCode("PRJ-TEST");
        project.setName("Demo project");
        project.setStatus(status);
        project.setProgressPercentage(progress);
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

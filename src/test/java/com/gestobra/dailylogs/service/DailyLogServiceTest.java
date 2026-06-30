package com.gestobra.dailylogs.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.dailylogs.dto.DailyLogRequest;
import com.gestobra.dailylogs.entity.DailyLog;
import com.gestobra.dailylogs.enums.WeatherType;
import com.gestobra.dailylogs.repository.DailyLogRepository;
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
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DailyLogServiceTest {

    @Mock
    DailyLogRepository dailyLogRepository;

    @Mock
    ProjectRepository projectRepository;

    @InjectMocks
    DailyLogService dailyLogService;

    @Test
    void shouldCreateValidDailyLog() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.IN_PROGRESS)));
        when(dailyLogRepository.existsByProjectIdAndLogDate(projectId, LocalDate.of(2026, 6, 20))).thenReturn(false);
        when(dailyLogRepository.save(any())).thenAnswer(invocation -> {
            DailyLog log = invocation.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });

        var response = dailyLogService.create(projectId, request(6, "Daily summary", "Activities"), user(), false);

        assertThat(response.workerCount()).isEqualTo(6);
        assertThat(response.weather()).isEqualTo(WeatherType.SUNNY);
    }

    @Test
    void shouldBlockDuplicateProjectDate() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.IN_PROGRESS)));
        when(dailyLogRepository.existsByProjectIdAndLogDate(projectId, LocalDate.of(2026, 6, 20))).thenReturn(true);

        assertThatThrownBy(() -> dailyLogService.create(projectId, request(6, "Daily summary", "Activities"), user(), false))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Daily log already exists for this project and date");
    }

    @Test
    void shouldBlockEmptySummaryAndActivities() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.IN_PROGRESS)));

        assertThatThrownBy(() -> dailyLogService.create(projectId, request(6, " ", " "), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Daily log requires summary or activities");
    }

    @Test
    void shouldBlockDailyLogOnCancelledProject() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.CANCELLED)));

        assertThatThrownBy(() -> dailyLogService.create(projectId, request(6, "Daily summary", "Activities"), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Project does not allow daily logs in its current status");
    }

    private DailyLogRequest request(int workerCount, String summary, String activities) {
        return new DailyLogRequest(
                LocalDate.of(2026, 6, 20),
                WeatherType.SUNNY,
                summary,
                workerCount,
                activities,
                null,
                "Cement",
                null
        );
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

package com.gestobra.dailylogs.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.dailylogs.dto.*;
import com.gestobra.dailylogs.entity.DailyLog;
import com.gestobra.dailylogs.enums.WeatherType;
import com.gestobra.dailylogs.mapper.DailyLogMapper;
import com.gestobra.dailylogs.repository.DailyLogRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class DailyLogService {

    private final DailyLogRepository dailyLogRepository;
    private final ProjectRepository projectRepository;

    public DailyLogService(DailyLogRepository dailyLogRepository,
                           ProjectRepository projectRepository) {
        this.dailyLogRepository = dailyLogRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public Page<DailyLogResponse> findAll(String search,
                                          UUID projectId,
                                          WeatherType weather,
                                          LocalDate dateFrom,
                                          LocalDate dateTo,
                                          UUID createdBy,
                                          Pageable pageable) {
        return dailyLogRepository.search(normalizeOptional(search), projectId, weather, dateFrom, dateTo, createdBy, pageable)
                .map(DailyLogMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DailyLogResponse findById(UUID id) {
        return DailyLogMapper.toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<DailyLogResponse> recent(Pageable pageable) {
        return dailyLogRepository.findRecent(pageable).map(DailyLogMapper::toResponse);
    }

    @Transactional
    public DailyLogResponse create(UUID projectId, DailyLogRequest request, User createdBy, boolean admin) {
        Project project = findProject(projectId);
        ensureProjectAcceptsLogs(project, admin);
        validateContent(request.summary(), request.activities());
        if (dailyLogRepository.existsByProjectIdAndLogDate(projectId, request.logDate())) {
            throw new ConflictException("Daily log already exists for this project and date");
        }
        DailyLog log = new DailyLog();
        log.setProject(project);
        log.setCreatedBy(createdBy);
        apply(log, request.logDate(), request.weather(), request.summary(), request.workerCount(), request.activities(),
                request.issues(), request.materialsUsed(), request.observations());
        return DailyLogMapper.toResponse(dailyLogRepository.save(log));
    }

    @Transactional
    public DailyLogResponse update(UUID id, DailyLogUpdateRequest request, boolean admin) {
        DailyLog log = findEntity(id);
        ensureProjectAcceptsLogs(log.getProject(), admin);
        validateContent(request.summary(), request.activities());
        dailyLogRepository.findByProjectIdAndLogDate(log.getProject().getId(), request.logDate())
                .filter(existing -> !existing.getId().equals(log.getId()))
                .ifPresent(existing -> {
                    throw new ConflictException("Daily log already exists for this project and date");
                });
        apply(log, request.logDate(), request.weather(), request.summary(), request.workerCount(), request.activities(),
                request.issues(), request.materialsUsed(), request.observations());
        return DailyLogMapper.toResponse(dailyLogRepository.save(log));
    }

    @Transactional
    public void delete(UUID id) {
        dailyLogRepository.delete(findEntity(id));
    }

    public DailyLog findEntity(UUID id) {
        return dailyLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Daily log not found"));
    }

    private void apply(DailyLog log,
                       LocalDate logDate,
                       WeatherType weather,
                       String summary,
                       Integer workerCount,
                       String activities,
                       String issues,
                       String materialsUsed,
                       String observations) {
        log.setLogDate(logDate);
        log.setWeather(weather);
        log.setSummary(normalizeOptional(summary));
        log.setWorkerCount(workerCount);
        log.setActivities(normalizeOptional(activities));
        log.setIssues(normalizeOptional(issues));
        log.setMaterialsUsed(normalizeOptional(materialsUsed));
        log.setObservations(normalizeOptional(observations));
    }

    private Project findProject(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private void validateContent(String summary, String activities) {
        if ((summary == null || summary.isBlank()) && (activities == null || activities.isBlank())) {
            throw new BusinessRuleException("Daily log requires summary or activities");
        }
    }

    private void ensureProjectAcceptsLogs(Project project, boolean admin) {
        if (!admin && (project.getStatus() == ProjectStatus.COMPLETED || project.getStatus() == ProjectStatus.CANCELLED)) {
            throw new BusinessRuleException("Project does not allow daily logs in its current status");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

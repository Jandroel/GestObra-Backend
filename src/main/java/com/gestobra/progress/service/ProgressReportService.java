package com.gestobra.progress.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.progress.dto.*;
import com.gestobra.progress.entity.ProgressReport;
import com.gestobra.progress.enums.ProgressReportStatus;
import com.gestobra.progress.mapper.ProgressReportMapper;
import com.gestobra.progress.repository.ProgressEvidenceRepository;
import com.gestobra.progress.repository.ProgressReportRepository;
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
public class ProgressReportService {

    private final ProgressReportRepository progressReportRepository;
    private final ProgressEvidenceRepository evidenceRepository;
    private final ProjectRepository projectRepository;

    public ProgressReportService(ProgressReportRepository progressReportRepository,
                                 ProgressEvidenceRepository evidenceRepository,
                                 ProjectRepository projectRepository) {
        this.progressReportRepository = progressReportRepository;
        this.evidenceRepository = evidenceRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProgressReportResponse> findAll(String search,
                                                UUID projectId,
                                                ProgressReportStatus status,
                                                LocalDate dateFrom,
                                                LocalDate dateTo,
                                                UUID createdBy,
                                                Pageable pageable) {
        return progressReportRepository.search(normalizeOptional(search), projectId, status, dateFrom, dateTo, createdBy, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProgressReportResponse findById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public ProgressTimelineResponse timeline(UUID projectId) {
        Project project = findProject(projectId);
        var reports = progressReportRepository.findTimelineByProjectId(projectId).stream()
                .map(this::toResponse)
                .toList();
        return new ProgressTimelineResponse(project.getId(), project.getName(), project.getProgressPercentage(), reports);
    }

    @Transactional
    public ProgressReportResponse create(UUID projectId, ProgressReportRequest request, User createdBy, boolean admin) {
        Project project = findProject(projectId);
        ensureProjectAcceptsProgress(project, admin);
        validatePercentage(request.percentage(), project.getProgressPercentage(), admin);

        ProgressReport report = new ProgressReport();
        report.setProject(project);
        report.setCreatedBy(createdBy);
        apply(report, request.reportDate(), request.percentage(), request.description(), request.observations(), request.status());
        updateProjectProgress(project, report.getPercentage());
        return toResponse(progressReportRepository.save(report));
    }

    @Transactional
    public ProgressReportResponse update(UUID id, ProgressReportUpdateRequest request, boolean admin) {
        ProgressReport report = findEntity(id);
        Project project = report.getProject();
        ensureProjectAcceptsProgress(project, admin);
        int baseline = currentProgressExcluding(report);
        validatePercentage(request.percentage(), baseline, admin);
        apply(report, request.reportDate(), request.percentage(), request.description(), request.observations(), request.status());
        recalculateProjectProgress(project);
        return toResponse(progressReportRepository.save(report));
    }

    @Transactional
    public ProgressReportResponse updateStatus(UUID id, ProgressReportStatusUpdateRequest request) {
        ProgressReport report = findEntity(id);
        report.setStatus(request.status());
        return toResponse(progressReportRepository.save(report));
    }

    @Transactional
    public void delete(UUID id) {
        ProgressReport report = findEntity(id);
        if (evidenceRepository.existsByProgressReportId(id)) {
            throw new BusinessRuleException("Progress reports with evidences cannot be deleted");
        }
        Project project = report.getProject();
        progressReportRepository.delete(report);
        recalculateProjectProgress(project);
    }

    public ProgressReport findEntity(UUID id) {
        return progressReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Progress report not found"));
    }

    private ProgressReportResponse toResponse(ProgressReport report) {
        return ProgressReportMapper.toResponse(
                report,
                evidenceRepository.findByProgressReportIdOrderByUploadedAtDesc(report.getId())
        );
    }

    private void apply(ProgressReport report,
                       LocalDate reportDate,
                       Integer percentage,
                       String description,
                       String observations,
                       ProgressReportStatus status) {
        report.setReportDate(reportDate);
        report.setPercentage(percentage);
        report.setDescription(description.trim());
        report.setObservations(normalizeOptional(observations));
        report.setStatus(status == null ? ProgressReportStatus.SUBMITTED : status);
    }

    private Project findProject(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private void ensureProjectAcceptsProgress(Project project, boolean admin) {
        if (!admin && (project.getStatus() == ProjectStatus.COMPLETED || project.getStatus() == ProjectStatus.CANCELLED)) {
            throw new BusinessRuleException("Project does not allow progress changes in its current status");
        }
    }

    private void validatePercentage(Integer percentage, Integer currentProjectProgress, boolean admin) {
        if (percentage == null || percentage < 0 || percentage > 100) {
            throw new BusinessRuleException("Progress percentage must be between 0 and 100");
        }
        if (!admin && percentage < currentProjectProgress) {
            throw new BusinessRuleException("Progress report cannot reduce current project progress");
        }
    }

    private int currentProgressExcluding(ProgressReport excluded) {
        return progressReportRepository.findTimelineByProjectId(excluded.getProject().getId()).stream()
                .filter(report -> !report.getId().equals(excluded.getId()))
                .mapToInt(ProgressReport::getPercentage)
                .max()
                .orElse(0);
    }

    private void updateProjectProgress(Project project, int percentage) {
        if (percentage > project.getProgressPercentage()) {
            project.setProgressPercentage(percentage);
            if (percentage == 100) {
                project.setStatus(ProjectStatus.COMPLETED);
            }
            projectRepository.save(project);
        }
    }

    private void recalculateProjectProgress(Project project) {
        int progress = progressReportRepository.findTimelineByProjectId(project.getId()).stream()
                .mapToInt(ProgressReport::getPercentage)
                .max()
                .orElse(0);
        project.setProgressPercentage(progress);
        if (progress == 100) {
            project.setStatus(ProjectStatus.COMPLETED);
        } else if (project.getStatus() == ProjectStatus.COMPLETED) {
            project.setStatus(ProjectStatus.IN_PROGRESS);
        }
        projectRepository.save(project);
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

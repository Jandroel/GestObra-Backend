package com.gestobra.progress.service;

import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.files.dto.FileUploadResponse;
import com.gestobra.files.service.FileStorageService;
import com.gestobra.progress.dto.ProgressEvidenceResponse;
import com.gestobra.progress.dto.ProgressEvidenceUploadResponse;
import com.gestobra.progress.entity.ProgressEvidence;
import com.gestobra.progress.entity.ProgressReport;
import com.gestobra.progress.mapper.ProgressEvidenceMapper;
import com.gestobra.progress.repository.ProgressEvidenceRepository;
import com.gestobra.progress.repository.ProgressReportRepository;
import com.gestobra.users.entity.User;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProgressEvidenceService {

    private final ProgressEvidenceRepository evidenceRepository;
    private final ProgressReportRepository progressReportRepository;
    private final FileStorageService fileStorageService;

    public ProgressEvidenceService(ProgressEvidenceRepository evidenceRepository,
                                   ProgressReportRepository progressReportRepository,
                                   FileStorageService fileStorageService) {
        this.evidenceRepository = evidenceRepository;
        this.progressReportRepository = progressReportRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public Page<ProgressEvidenceResponse> findAll(UUID projectId,
                                                  UUID progressReportId,
                                                  String contentType,
                                                  LocalDateTime dateFrom,
                                                  LocalDateTime dateTo,
                                                  Pageable pageable) {
        return evidenceRepository.search(projectId, progressReportId, normalizeOptional(contentType), dateFrom, dateTo, pageable)
                .map(ProgressEvidenceMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ProgressEvidenceResponse> findByProgressReport(UUID progressReportId) {
        return evidenceRepository.findByProgressReportIdOrderByUploadedAtDesc(progressReportId).stream()
                .map(ProgressEvidenceMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProgressEvidenceResponse> findByProject(UUID projectId) {
        return evidenceRepository.findByProjectIdOrderByUploadedAtDesc(projectId).stream()
                .map(ProgressEvidenceMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProgressEvidenceResponse findById(UUID id) {
        return ProgressEvidenceMapper.toResponse(findEntity(id));
    }

    @Transactional
    public ProgressEvidenceUploadResponse upload(UUID progressReportId, MultipartFile file, String caption, User uploadedBy) {
        ProgressReport report = progressReportRepository.findById(progressReportId)
                .orElseThrow(() -> new ResourceNotFoundException("Progress report not found"));
        ProgressEvidence evidence = new ProgressEvidence();
        evidence.setProgressReport(report);
        evidence.setProject(report.getProject());
        evidence.setOriginalFileName(file.getOriginalFilename() == null ? "evidence" : file.getOriginalFilename());
        evidence.setContentType(file.getContentType());
        evidence.setSizeBytes(file.getSize());
        evidence.setCaption(normalizeOptional(caption));
        evidence.setUploadedBy(uploadedBy);
        evidence.setFileName("pending");
        evidence.setFileUrl("pending");
        evidence.setFilePath("pending");
        ProgressEvidence saved = evidenceRepository.save(evidence);
        FileUploadResponse upload = fileStorageService.storeEvidence(saved.getId(), file);
        saved.setFileName(upload.fileName());
        saved.setFileUrl(upload.fileUrl());
        saved.setFilePath(upload.fileName());
        ProgressEvidence response = evidenceRepository.save(saved);
        return new ProgressEvidenceUploadResponse(ProgressEvidenceMapper.toResponse(response), "Evidence uploaded successfully");
    }

    @Transactional
    public void delete(UUID id) {
        ProgressEvidence evidence = findEntity(id);
        evidenceRepository.delete(evidence);
        fileStorageService.deleteEvidenceFile(evidence.getFilePath());
    }

    @Transactional(readOnly = true)
    public Resource loadFile(UUID id) {
        ProgressEvidence evidence = findEntity(id);
        return fileStorageService.loadEvidence(evidence.getFilePath());
    }

    public ProgressEvidence findEntity(UUID id) {
        return evidenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence not found"));
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

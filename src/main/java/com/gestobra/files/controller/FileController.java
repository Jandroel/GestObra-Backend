package com.gestobra.files.controller;

import com.gestobra.progress.entity.ProgressEvidence;
import com.gestobra.progress.service.ProgressEvidenceService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    private final ProgressEvidenceService progressEvidenceService;

    public FileController(ProgressEvidenceService progressEvidenceService) {
        this.progressEvidenceService = progressEvidenceService;
    }

    @GetMapping("/evidences/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<Resource> evidence(@PathVariable UUID id) {
        ProgressEvidence evidence = progressEvidenceService.findEntity(id);
        Resource resource = progressEvidenceService.loadFile(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(evidence.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + evidence.getOriginalFileName() + "\"")
                .body(resource);
    }
}

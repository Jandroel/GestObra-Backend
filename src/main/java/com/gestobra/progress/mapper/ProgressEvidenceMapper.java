package com.gestobra.progress.mapper;

import com.gestobra.common.mapper.UserBriefMapper;
import com.gestobra.progress.dto.ProgressEvidenceResponse;
import com.gestobra.progress.entity.ProgressEvidence;

public final class ProgressEvidenceMapper {

    private ProgressEvidenceMapper() {
    }

    public static ProgressEvidenceResponse toResponse(ProgressEvidence evidence) {
        return new ProgressEvidenceResponse(
                evidence.getId(),
                evidence.getProgressReport().getId(),
                evidence.getProject().getId(),
                evidence.getFileName(),
                evidence.getOriginalFileName(),
                evidence.getFileUrl(),
                evidence.getContentType(),
                evidence.getSizeBytes(),
                evidence.getCaption(),
                UserBriefMapper.toBrief(evidence.getUploadedBy()),
                evidence.getUploadedAt()
        );
    }
}

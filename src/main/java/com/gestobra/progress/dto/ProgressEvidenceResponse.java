package com.gestobra.progress.dto;

import com.gestobra.common.dto.UserBriefResponse;

import java.time.LocalDateTime;
import java.util.UUID;

public record ProgressEvidenceResponse(
        UUID id,
        UUID progressReportId,
        UUID projectId,
        String fileName,
        String originalFileName,
        String fileUrl,
        String contentType,
        Long sizeBytes,
        String caption,
        UserBriefResponse uploadedBy,
        LocalDateTime uploadedAt
) {
}

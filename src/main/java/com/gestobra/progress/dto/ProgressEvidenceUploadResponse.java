package com.gestobra.progress.dto;

public record ProgressEvidenceUploadResponse(
        ProgressEvidenceResponse evidence,
        String message
) {
}

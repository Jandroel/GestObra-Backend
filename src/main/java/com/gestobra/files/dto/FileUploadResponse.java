package com.gestobra.files.dto;

public record FileUploadResponse(
        String fileName,
        String fileUrl,
        String contentType,
        Long sizeBytes
) {
}

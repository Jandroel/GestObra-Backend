package com.gestobra.files.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.files.dto.FileUploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf"
    );

    private final Path evidenceStoragePath;
    private final long maxSizeBytes;

    public FileStorageService(@Value("${app.files.evidence-storage-path:./data/evidences}") String evidenceStoragePath,
                              @Value("${app.files.max-evidence-size-bytes:8388608}") long maxSizeBytes) {
        this.evidenceStoragePath = Path.of(evidenceStoragePath).toAbsolutePath().normalize();
        this.maxSizeBytes = maxSizeBytes;
    }

    public FileUploadResponse storeEvidence(UUID evidenceId, MultipartFile file) {
        validate(file);
        String extension = extension(file.getOriginalFilename(), file.getContentType());
        String fileName = evidenceId + extension;
        try {
            Files.createDirectories(evidenceStoragePath);
            Path target = evidenceStoragePath.resolve(fileName).normalize();
            if (!target.startsWith(evidenceStoragePath)) {
                throw new BusinessRuleException("Invalid file path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return new FileUploadResponse(fileName, "/api/v1/files/evidences/" + evidenceId, file.getContentType(), file.getSize());
        } catch (IOException ex) {
            throw new BusinessRuleException("Could not store evidence file");
        }
    }

    public Resource loadEvidence(String fileName) {
        try {
            Path filePath = evidenceStoragePath.resolve(fileName).normalize();
            if (!filePath.startsWith(evidenceStoragePath) || !Files.exists(filePath)) {
                throw new ResourceNotFoundException("Evidence file not found");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Evidence file not found");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Evidence file not found");
        }
    }

    public void deleteEvidenceFile(String fileName) {
        try {
            Path filePath = evidenceStoragePath.resolve(fileName).normalize();
            if (filePath.startsWith(evidenceStoragePath)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
            // Metadata deletion should not be blocked by a missing local file.
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Evidence file is required");
        }
        if (file.getContentType() == null || !ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BusinessRuleException("Evidence file type is not allowed");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BusinessRuleException("Evidence file exceeds the maximum allowed size");
        }
    }

    private String extension(String originalFileName, String contentType) {
        if (originalFileName != null && originalFileName.contains(".")) {
            String ext = originalFileName.substring(originalFileName.lastIndexOf('.')).toLowerCase();
            if (ext.length() <= 10 && ext.matches("\\.[a-z0-9]+")) {
                return ext;
            }
        }
        return switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "application/pdf" -> ".pdf";
            default -> ".bin";
        };
    }
}

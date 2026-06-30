package com.gestobra.files.service;

import com.gestobra.common.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldStoreAllowedEvidenceFileWithoutAbsolutePublicUrl() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 1024);
        MockMultipartFile file = new MockMultipartFile("file", "progress.jpg", "image/jpeg", "demo".getBytes());
        UUID evidenceId = UUID.randomUUID();

        var response = service.storeEvidence(evidenceId, file);

        assertThat(response.fileName()).endsWith(".jpg");
        assertThat(response.fileUrl()).isEqualTo("/api/v1/files/evidences/" + evidenceId);
        assertThat(response.fileUrl()).doesNotContain(tempDir.toString());
    }

    @Test
    void shouldRejectUnsupportedContentType() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 1024);
        MockMultipartFile file = new MockMultipartFile("file", "script.exe", "application/octet-stream", "demo".getBytes());

        assertThatThrownBy(() -> service.storeEvidence(UUID.randomUUID(), file))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Evidence file type is not allowed");
    }

    @Test
    void shouldRejectOversizedFile() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 3);
        MockMultipartFile file = new MockMultipartFile("file", "progress.png", "image/png", "demo".getBytes());

        assertThatThrownBy(() -> service.storeEvidence(UUID.randomUUID(), file))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Evidence file exceeds the maximum allowed size");
    }
}

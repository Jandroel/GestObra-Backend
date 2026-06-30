package com.gestobra.progress.repository;

import com.gestobra.progress.entity.ProgressEvidence;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ProgressEvidenceRepository extends JpaRepository<ProgressEvidence, UUID> {

    List<ProgressEvidence> findByProgressReportIdOrderByUploadedAtDesc(UUID progressReportId);

    List<ProgressEvidence> findByProjectIdOrderByUploadedAtDesc(UUID projectId);

    boolean existsByProgressReportId(UUID progressReportId);

    @Query("""
            SELECT pe FROM ProgressEvidence pe
            WHERE (:projectId IS NULL OR pe.project.id = :projectId)
              AND (:progressReportId IS NULL OR pe.progressReport.id = :progressReportId)
              AND (:contentType IS NULL OR pe.contentType = :contentType)
              AND (:dateFrom IS NULL OR pe.uploadedAt >= :dateFrom)
              AND (:dateTo IS NULL OR pe.uploadedAt <= :dateTo)
            """)
    Page<ProgressEvidence> search(@Param("projectId") UUID projectId,
                                  @Param("progressReportId") UUID progressReportId,
                                  @Param("contentType") String contentType,
                                  @Param("dateFrom") LocalDateTime dateFrom,
                                  @Param("dateTo") LocalDateTime dateTo,
                                  Pageable pageable);
}

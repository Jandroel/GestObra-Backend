package com.gestobra.progress.repository;

import com.gestobra.progress.entity.ProgressReport;
import com.gestobra.progress.enums.ProgressReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ProgressReportRepository extends JpaRepository<ProgressReport, UUID> {

    @Query("SELECT pr FROM ProgressReport pr WHERE pr.project.id = :projectId ORDER BY pr.reportDate DESC, pr.createdAt DESC")
    List<ProgressReport> findTimelineByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            SELECT pr FROM ProgressReport pr
            LEFT JOIN pr.createdBy creator
            WHERE (:projectId IS NULL OR pr.project.id = :projectId)
              AND (:status IS NULL OR pr.status = :status)
              AND (:createdBy IS NULL OR creator.id = :createdBy)
              AND (:dateFrom IS NULL OR pr.reportDate >= :dateFrom)
              AND (:dateTo IS NULL OR pr.reportDate <= :dateTo)
              AND (:search IS NULL OR
                   LOWER(pr.description) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(pr.observations, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(pr.project.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<ProgressReport> search(@Param("search") String search,
                                @Param("projectId") UUID projectId,
                                @Param("status") ProgressReportStatus status,
                                @Param("dateFrom") LocalDate dateFrom,
                                @Param("dateTo") LocalDate dateTo,
                                @Param("createdBy") UUID createdBy,
                                Pageable pageable);
}

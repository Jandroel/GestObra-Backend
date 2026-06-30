package com.gestobra.dailylogs.repository;

import com.gestobra.dailylogs.entity.DailyLog;
import com.gestobra.dailylogs.enums.WeatherType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface DailyLogRepository extends JpaRepository<DailyLog, UUID> {

    boolean existsByProjectIdAndLogDate(UUID projectId, LocalDate logDate);

    Optional<DailyLog> findByProjectIdAndLogDate(UUID projectId, LocalDate logDate);

    @Query("""
            SELECT dl FROM DailyLog dl
            LEFT JOIN dl.createdBy creator
            WHERE (:projectId IS NULL OR dl.project.id = :projectId)
              AND (:weather IS NULL OR dl.weather = :weather)
              AND (:createdBy IS NULL OR creator.id = :createdBy)
              AND (:dateFrom IS NULL OR dl.logDate >= :dateFrom)
              AND (:dateTo IS NULL OR dl.logDate <= :dateTo)
              AND (:search IS NULL OR
                   LOWER(COALESCE(dl.summary, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(dl.activities, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(dl.issues, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(dl.project.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<DailyLog> search(@Param("search") String search,
                          @Param("projectId") UUID projectId,
                          @Param("weather") WeatherType weather,
                          @Param("dateFrom") LocalDate dateFrom,
                          @Param("dateTo") LocalDate dateTo,
                          @Param("createdBy") UUID createdBy,
                          Pageable pageable);

    @Query("SELECT dl FROM DailyLog dl ORDER BY dl.logDate DESC, dl.createdAt DESC")
    Page<DailyLog> findRecent(Pageable pageable);
}

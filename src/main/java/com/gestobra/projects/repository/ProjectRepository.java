package com.gestobra.projects.repository;

import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectPriority;
import com.gestobra.projects.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    boolean existsByCodeIgnoreCase(String code);

    long countByClientId(UUID clientId);

    long countByClientIdAndStatusIn(UUID clientId, Collection<ProjectStatus> statuses);

    @Query("""
            SELECT p FROM Project p
            JOIN p.client c
            LEFT JOIN p.responsibleUser u
            WHERE (:status IS NULL OR p.status = :status)
              AND (:priority IS NULL OR p.priority = :priority)
              AND (:clientId IS NULL OR c.id = :clientId)
              AND (:responsibleUserId IS NULL OR u.id = :responsibleUserId)
              AND (:dateFrom IS NULL OR p.startDate >= :dateFrom)
              AND (:dateTo IS NULL OR p.startDate <= :dateTo)
              AND (:search IS NULL OR
                   LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(p.location, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Project> search(@Param("search") String search,
                         @Param("status") ProjectStatus status,
                         @Param("priority") ProjectPriority priority,
                         @Param("clientId") UUID clientId,
                         @Param("responsibleUserId") UUID responsibleUserId,
                         @Param("dateFrom") LocalDate dateFrom,
                         @Param("dateTo") LocalDate dateTo,
                         Pageable pageable);
}

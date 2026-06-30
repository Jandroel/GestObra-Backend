package com.gestobra.projectworkers.repository;

import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProjectWorkerRepository extends JpaRepository<ProjectWorker, UUID> {

    @Query("SELECT pw FROM ProjectWorker pw WHERE pw.project.id = :projectId")
    Page<ProjectWorker> findByProjectId(@Param("projectId") UUID projectId, Pageable pageable);

    @Query("SELECT pw FROM ProjectWorker pw WHERE pw.worker.id = :workerId")
    Page<ProjectWorker> findByWorkerId(@Param("workerId") UUID workerId, Pageable pageable);

    @Query("SELECT pw FROM ProjectWorker pw WHERE pw.worker.id = :workerId AND pw.status = :status")
    List<ProjectWorker> findByWorkerIdAndStatus(@Param("workerId") UUID workerId, @Param("status") AssignmentStatus status);

    @Query("SELECT COUNT(pw) FROM ProjectWorker pw WHERE pw.project.id = :projectId AND pw.status = :status")
    long countByProjectIdAndStatus(@Param("projectId") UUID projectId, @Param("status") AssignmentStatus status);

    @Query("SELECT COUNT(pw) FROM ProjectWorker pw WHERE pw.worker.id = :workerId AND pw.status = :status")
    long countByWorkerIdAndStatus(@Param("workerId") UUID workerId, @Param("status") AssignmentStatus status);

    @Query("""
            SELECT CASE WHEN COUNT(pw) > 0 THEN true ELSE false END FROM ProjectWorker pw
            WHERE pw.project.id = :projectId
              AND pw.worker.id = :workerId
              AND pw.status = :status
            """)
    boolean existsByProjectIdAndWorkerIdAndStatus(@Param("projectId") UUID projectId,
                                                  @Param("workerId") UUID workerId,
                                                  @Param("status") AssignmentStatus status);

    @Query("""
            SELECT pw FROM ProjectWorker pw
            WHERE (:status IS NULL OR pw.status = :status)
              AND (:workerId IS NULL OR pw.worker.id = :workerId)
              AND (:projectId IS NULL OR pw.project.id = :projectId)
            """)
    Page<ProjectWorker> search(@Param("status") AssignmentStatus status,
                               @Param("workerId") UUID workerId,
                               @Param("projectId") UUID projectId,
                               Pageable pageable);
}

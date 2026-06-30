package com.gestobra.tasks.repository;

import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    long countByProjectIdAndStatus(UUID projectId, TaskStatus status);

    long countByProjectIdAndCriticalTrueAndStatusIn(UUID projectId, Collection<TaskStatus> statuses);

    @Query("""
            SELECT t FROM ProjectTask t
            LEFT JOIN t.assignedToUser assignedUser
            WHERE (:projectId IS NULL OR t.project.id = :projectId)
              AND (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:assignedToUserId IS NULL OR assignedUser.id = :assignedToUserId)
              AND (:critical IS NULL OR t.critical = :critical)
              AND (:dateFrom IS NULL OR t.dueDate >= :dateFrom)
              AND (:dateTo IS NULL OR t.dueDate <= :dateTo)
              AND (:overdue IS NULL OR
                   (:overdue = true AND t.dueDate < CURRENT_DATE AND t.status NOT IN (com.gestobra.tasks.enums.TaskStatus.DONE, com.gestobra.tasks.enums.TaskStatus.CANCELLED)) OR
                   (:overdue = false AND (t.dueDate IS NULL OR t.dueDate >= CURRENT_DATE OR t.status IN (com.gestobra.tasks.enums.TaskStatus.DONE, com.gestobra.tasks.enums.TaskStatus.CANCELLED))))
              AND (:search IS NULL OR
                   LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(t.project.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Task> search(@Param("search") String search,
                      @Param("projectId") UUID projectId,
                      @Param("status") TaskStatus status,
                      @Param("priority") TaskPriority priority,
                      @Param("assignedToUserId") UUID assignedToUserId,
                      @Param("critical") Boolean critical,
                      @Param("overdue") Boolean overdue,
                      @Param("dateFrom") LocalDate dateFrom,
                      @Param("dateTo") LocalDate dateTo,
                      Pageable pageable);

    @Query("""
            SELECT t FROM ProjectTask t
            WHERE t.dueDate < CURRENT_DATE
              AND t.status NOT IN (com.gestobra.tasks.enums.TaskStatus.DONE, com.gestobra.tasks.enums.TaskStatus.CANCELLED)
            """)
    Page<Task> findOverdue(Pageable pageable);

    @Query("""
            SELECT t FROM ProjectTask t
            WHERE t.critical = true
              AND t.status NOT IN (com.gestobra.tasks.enums.TaskStatus.DONE, com.gestobra.tasks.enums.TaskStatus.CANCELLED)
            """)
    Page<Task> findCriticalPending(Pageable pageable);
}

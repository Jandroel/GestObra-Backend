package com.gestobra.costs.repository;

import com.gestobra.costs.entity.ProjectExpense;
import com.gestobra.costs.enums.ExpenseCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ProjectExpenseRepository extends JpaRepository<ProjectExpense, UUID> {

    List<ProjectExpense> findByProjectIdAndActiveTrueOrderByExpenseDateDesc(UUID projectId);

    @Query("""
            SELECT COALESCE(SUM(pe.amount), 0) FROM ProjectExpense pe
            WHERE pe.project.id = :projectId AND pe.active = true
            """)
    BigDecimal sumActiveByProjectId(@Param("projectId") UUID projectId);

    @Query("""
            SELECT pe.category, COALESCE(SUM(pe.amount), 0) FROM ProjectExpense pe
            WHERE pe.active = true
              AND (:projectId IS NULL OR pe.project.id = :projectId)
              AND (:dateFrom IS NULL OR pe.expenseDate >= :dateFrom)
              AND (:dateTo IS NULL OR pe.expenseDate <= :dateTo)
            GROUP BY pe.category
            ORDER BY pe.category
            """)
    List<Object[]> categorySummary(@Param("projectId") UUID projectId,
                                   @Param("dateFrom") LocalDate dateFrom,
                                   @Param("dateTo") LocalDate dateTo);

    @Query("""
            SELECT pe FROM ProjectExpense pe
            JOIN pe.project p
            LEFT JOIN pe.createdBy creator
            WHERE pe.active = true
              AND (:projectId IS NULL OR p.id = :projectId)
              AND (:category IS NULL OR pe.category = :category)
              AND (:createdBy IS NULL OR creator.id = :createdBy)
              AND (:dateFrom IS NULL OR pe.expenseDate >= :dateFrom)
              AND (:dateTo IS NULL OR pe.expenseDate <= :dateTo)
              AND (:search IS NULL OR
                   LOWER(pe.description) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(p.code) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<ProjectExpense> search(@Param("search") String search,
                                @Param("projectId") UUID projectId,
                                @Param("category") ExpenseCategory category,
                                @Param("dateFrom") LocalDate dateFrom,
                                @Param("dateTo") LocalDate dateTo,
                                @Param("createdBy") UUID createdBy,
                                Pageable pageable);
}

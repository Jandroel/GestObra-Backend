package com.gestobra.workers.repository;

import com.gestobra.workers.entity.Worker;
import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface WorkerRepository extends JpaRepository<Worker, UUID> {

    boolean existsByDocumentNumberIgnoreCase(String documentNumber);

    @Query("""
            SELECT w FROM Worker w
            WHERE (:status IS NULL OR w.status = :status)
              AND (:trade IS NULL OR w.trade = :trade)
              AND (:search IS NULL OR
                   LOWER(w.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(w.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(w.documentNumber) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Worker> search(@Param("search") String search,
                        @Param("status") WorkerStatus status,
                        @Param("trade") WorkerTrade trade,
                        Pageable pageable);
}

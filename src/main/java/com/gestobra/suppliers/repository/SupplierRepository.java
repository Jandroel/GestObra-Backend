package com.gestobra.suppliers.repository;

import com.gestobra.suppliers.entity.Supplier;
import com.gestobra.suppliers.enums.SupplierStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

    boolean existsByDocumentNumberIgnoreCase(String documentNumber);

    @Query("""
            SELECT s FROM Supplier s
            WHERE (:status IS NULL OR s.status = :status)
              AND (:search IS NULL OR
                   LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(s.documentNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(s.contactName, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Supplier> search(@Param("search") String search,
                          @Param("status") SupplierStatus status,
                          Pageable pageable);
}

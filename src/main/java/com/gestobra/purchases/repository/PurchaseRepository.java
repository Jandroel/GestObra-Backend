package com.gestobra.purchases.repository;

import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.enums.PurchaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {

    boolean existsByPurchaseNumberIgnoreCase(String purchaseNumber);

    long countBySupplierId(UUID supplierId);

    Optional<Purchase> findTopBySupplierIdOrderByPurchaseDateDesc(UUID supplierId);

    @Query("""
            SELECT p FROM Purchase p
            LEFT JOIN p.project project
            WHERE (:supplierId IS NULL OR p.supplier.id = :supplierId)
              AND (:projectId IS NULL OR project.id = :projectId)
              AND (:status IS NULL OR p.status = :status)
              AND (:dateFrom IS NULL OR p.purchaseDate >= :dateFrom)
              AND (:dateTo IS NULL OR p.purchaseDate <= :dateTo)
              AND (:search IS NULL OR
                   LOWER(p.purchaseNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(p.supplier.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(p.notes, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Purchase> search(@Param("search") String search,
                          @Param("status") PurchaseStatus status,
                          @Param("supplierId") UUID supplierId,
                          @Param("projectId") UUID projectId,
                          @Param("dateFrom") LocalDate dateFrom,
                          @Param("dateTo") LocalDate dateTo,
                          Pageable pageable);
}

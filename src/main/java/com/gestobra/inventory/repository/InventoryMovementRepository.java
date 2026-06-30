package com.gestobra.inventory.repository;

import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.inventory.enums.InventoryMovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {

    Optional<InventoryMovement> findTopByMaterialIdOrderByCreatedAtDesc(UUID materialId);

    @Query("SELECT im FROM InventoryMovement im WHERE im.material.id = :materialId ORDER BY im.movementDate DESC, im.createdAt DESC")
    List<InventoryMovement> findKardexByMaterialId(@Param("materialId") UUID materialId);

    @Query("SELECT im FROM InventoryMovement im ORDER BY im.createdAt DESC")
    List<InventoryMovement> findRecent(Pageable pageable);

    @Query("""
            SELECT im FROM InventoryMovement im
            LEFT JOIN im.project project
            LEFT JOIN im.purchase purchase
            WHERE (:materialId IS NULL OR im.material.id = :materialId)
              AND (:projectId IS NULL OR project.id = :projectId)
              AND (:purchaseId IS NULL OR purchase.id = :purchaseId)
              AND (:type IS NULL OR im.type = :type)
              AND (:dateFrom IS NULL OR im.movementDate >= :dateFrom)
              AND (:dateTo IS NULL OR im.movementDate <= :dateTo)
              AND (:search IS NULL OR
                   LOWER(im.material.sku) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(im.material.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(im.reason, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<InventoryMovement> search(@Param("search") String search,
                                   @Param("materialId") UUID materialId,
                                   @Param("projectId") UUID projectId,
                                   @Param("purchaseId") UUID purchaseId,
                                   @Param("type") InventoryMovementType type,
                                   @Param("dateFrom") LocalDate dateFrom,
                                   @Param("dateTo") LocalDate dateTo,
                                   Pageable pageable);
}

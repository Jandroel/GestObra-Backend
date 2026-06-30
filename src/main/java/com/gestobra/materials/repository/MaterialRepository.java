package com.gestobra.materials.repository;

import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.enums.StockStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public interface MaterialRepository extends JpaRepository<Material, UUID>, JpaSpecificationExecutor<Material> {

    boolean existsBySkuIgnoreCase(String sku);

    long countByStatus(MaterialStatus status);

    default Page<Material> search(String search,
                                  MaterialStatus status,
                                  String category,
                                  MaterialUnit unit,
                                  StockStatus stockStatus,
                                  Pageable pageable) {
        return findAll(filter(search, status, category, unit, stockStatus), pageable);
    }

    @Query("""
            SELECT m FROM Material m
            WHERE m.status = com.gestobra.materials.enums.MaterialStatus.ACTIVE
              AND m.currentStock <= m.minimumStock
            ORDER BY m.currentStock ASC
            """)
    List<Material> findLowStockMaterials();

    private static Specification<Material> filter(String search,
                                                  MaterialStatus status,
                                                  String category,
                                                  MaterialUnit unit,
                                                  StockStatus stockStatus) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(cb.coalesce(root.<String>get("category"), "")),
                        category.trim().toLowerCase(Locale.ROOT)
                ));
            }
            if (unit != null) {
                predicates.add(cb.equal(root.get("unit"), unit));
            }
            if (stockStatus != null) {
                var currentStock = root.<BigDecimal>get("currentStock");
                var minimumStock = root.<BigDecimal>get("minimumStock");
                predicates.add(switch (stockStatus) {
                    case OUT_OF_STOCK -> cb.equal(currentStock, BigDecimal.ZERO);
                    case LOW_STOCK -> cb.and(
                            cb.greaterThan(currentStock, BigDecimal.ZERO),
                            cb.lessThanOrEqualTo(currentStock, minimumStock)
                    );
                    case NORMAL -> cb.greaterThan(currentStock, minimumStock);
                });
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("sku")), like),
                        cb.like(cb.lower(root.<String>get("name")), like),
                        cb.like(cb.lower(cb.coalesce(root.<String>get("category"), "")), like)
                ));
            }

            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}

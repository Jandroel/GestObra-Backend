package com.gestobra.materials.mapper;

import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.materials.dto.LowStockMaterialResponse;
import com.gestobra.materials.dto.MaterialResponse;
import com.gestobra.materials.dto.MaterialSummaryResponse;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.StockStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class MaterialMapper {

    private MaterialMapper() {
    }

    public static MaterialSummaryResponse toSummary(Material material) {
        return new MaterialSummaryResponse(
                material.getId(),
                material.getSku(),
                material.getName(),
                material.getUnit(),
                material.getCurrentStock(),
                material.getStatus(),
                stockStatus(material)
        );
    }

    public static MaterialResponse toResponse(Material material, InventoryMovement lastMovement) {
        LocalDateTime lastMovementDate = lastMovement == null ? null : lastMovement.getCreatedAt();
        return new MaterialResponse(
                material.getId(),
                material.getSku(),
                material.getName(),
                material.getDescription(),
                material.getCategory(),
                material.getUnit(),
                material.getCurrentStock(),
                material.getMinimumStock(),
                material.getReferenceCost(),
                material.getStatus(),
                stockStatus(material),
                lastMovementDate,
                material.getCreatedAt(),
                material.getUpdatedAt()
        );
    }

    public static LowStockMaterialResponse toLowStock(Material material) {
        return new LowStockMaterialResponse(
                material.getId(),
                material.getSku(),
                material.getName(),
                material.getUnit(),
                material.getCurrentStock(),
                material.getMinimumStock(),
                stockStatus(material)
        );
    }

    public static StockStatus stockStatus(Material material) {
        if (material.getCurrentStock().compareTo(BigDecimal.ZERO) == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (material.getCurrentStock().compareTo(material.getMinimumStock()) <= 0) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.NORMAL;
    }
}

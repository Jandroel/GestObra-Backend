package com.gestobra.materials.dto;

import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.enums.StockStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MaterialResponse(
        UUID id,
        String sku,
        String name,
        String description,
        String category,
        MaterialUnit unit,
        BigDecimal currentStock,
        BigDecimal minimumStock,
        BigDecimal referenceCost,
        MaterialStatus status,
        StockStatus stockStatus,
        LocalDateTime lastMovementDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

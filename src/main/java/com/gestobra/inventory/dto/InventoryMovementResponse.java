package com.gestobra.inventory.dto;

import com.gestobra.common.dto.UserBriefResponse;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.materials.dto.MaterialSummaryResponse;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;
import com.gestobra.purchases.dto.PurchaseSummaryResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record InventoryMovementResponse(
        UUID id,
        MaterialSummaryResponse material,
        ProjectBriefResponse project,
        PurchaseSummaryResponse purchase,
        InventoryMovementType type,
        BigDecimal quantity,
        BigDecimal unitCost,
        BigDecimal totalCost,
        String reason,
        LocalDate movementDate,
        UserBriefResponse createdBy,
        BigDecimal stockBefore,
        BigDecimal stockAfter,
        LocalDateTime createdAt
) {
}

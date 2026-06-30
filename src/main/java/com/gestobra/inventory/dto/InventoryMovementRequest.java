package com.gestobra.inventory.dto;

import com.gestobra.inventory.enums.InventoryMovementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InventoryMovementRequest(
        @NotNull(message = "Material is required")
        UUID materialId,
        UUID projectId,
        UUID purchaseId,

        @NotNull(message = "Movement type is required")
        InventoryMovementType type,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        BigDecimal quantity,

        @NotNull(message = "Unit cost is required")
        @DecimalMin(value = "0.00", message = "Unit cost cannot be negative")
        BigDecimal unitCost,

        @Size(max = 500, message = "Reason must be at most 500 characters")
        String reason,

        @NotNull(message = "Movement date is required")
        LocalDate movementDate
) {
}

package com.gestobra.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InventoryAdjustmentRequest(
        @NotNull(message = "Material is required")
        UUID materialId,
        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        BigDecimal quantity,
        @NotNull(message = "Unit cost is required")
        @DecimalMin(value = "0.00", message = "Unit cost cannot be negative")
        BigDecimal unitCost,
        @NotBlank(message = "Reason is required for adjustment movements")
        @Size(max = 500, message = "Reason must be at most 500 characters")
        String reason,
        @NotNull(message = "Movement date is required")
        LocalDate movementDate
) {
}

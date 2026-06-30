package com.gestobra.purchases.dto;

import com.gestobra.purchases.enums.PurchaseStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PurchaseUpdateRequest(
        @NotNull(message = "Supplier is required")
        UUID supplierId,

        UUID projectId,

        @NotBlank(message = "Purchase number is required")
        @Size(max = 60, message = "Purchase number must be at most 60 characters")
        String purchaseNumber,

        @NotNull(message = "Purchase date is required")
        LocalDate purchaseDate,

        @NotNull(message = "Tax is required")
        @DecimalMin(value = "0.00", message = "Tax cannot be negative")
        BigDecimal tax,

        @Size(max = 800, message = "Notes must be at most 800 characters")
        String notes,

        PurchaseStatus status,

        @NotEmpty(message = "Purchase must have at least one item")
        List<@Valid PurchaseItemRequest> items
) {
}

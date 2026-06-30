package com.gestobra.purchases.dto;

import com.gestobra.purchases.enums.PurchaseStatus;
import jakarta.validation.constraints.NotNull;

public record PurchaseStatusUpdateRequest(
        @NotNull(message = "Status is required")
        PurchaseStatus status
) {
}

package com.gestobra.purchases.dto;

import jakarta.validation.constraints.Size;

public record PurchaseReceiveRequest(
        @Size(max = 500, message = "Notes must be at most 500 characters")
        String notes
) {
}

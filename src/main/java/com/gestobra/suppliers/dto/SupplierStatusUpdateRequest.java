package com.gestobra.suppliers.dto;

import com.gestobra.suppliers.enums.SupplierStatus;
import jakarta.validation.constraints.NotNull;

public record SupplierStatusUpdateRequest(
        @NotNull(message = "Status is required")
        SupplierStatus status
) {
}

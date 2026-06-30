package com.gestobra.suppliers.dto;

import com.gestobra.suppliers.enums.SupplierStatus;

import java.util.UUID;

public record SupplierSummaryResponse(
        UUID id,
        String name,
        String documentNumber,
        SupplierStatus status
) {
}

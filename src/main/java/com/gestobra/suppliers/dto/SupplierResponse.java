package com.gestobra.suppliers.dto;

import com.gestobra.suppliers.enums.SupplierStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record SupplierResponse(
        UUID id,
        String name,
        String documentNumber,
        String email,
        String phone,
        String address,
        String contactName,
        SupplierStatus status,
        long purchaseCount,
        LocalDate lastPurchaseDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

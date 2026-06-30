package com.gestobra.suppliers.mapper;

import com.gestobra.suppliers.dto.SupplierResponse;
import com.gestobra.suppliers.dto.SupplierSummaryResponse;
import com.gestobra.suppliers.entity.Supplier;

import java.time.LocalDate;

public final class SupplierMapper {

    private SupplierMapper() {
    }

    public static SupplierSummaryResponse toSummary(Supplier supplier) {
        return new SupplierSummaryResponse(
                supplier.getId(),
                supplier.getName(),
                supplier.getDocumentNumber(),
                supplier.getStatus()
        );
    }

    public static SupplierResponse toResponse(Supplier supplier, long purchaseCount, LocalDate lastPurchaseDate) {
        return new SupplierResponse(
                supplier.getId(),
                supplier.getName(),
                supplier.getDocumentNumber(),
                supplier.getEmail(),
                supplier.getPhone(),
                supplier.getAddress(),
                supplier.getContactName(),
                supplier.getStatus(),
                purchaseCount,
                lastPurchaseDate,
                supplier.getCreatedAt(),
                supplier.getUpdatedAt()
        );
    }
}

package com.gestobra.purchases.dto;

import com.gestobra.common.dto.UserBriefResponse;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.suppliers.dto.SupplierSummaryResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PurchaseResponse(
        UUID id,
        SupplierSummaryResponse supplier,
        ProjectBriefResponse project,
        String purchaseNumber,
        LocalDate purchaseDate,
        PurchaseStatus status,
        List<PurchaseItemResponse> items,
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal total,
        String notes,
        UserBriefResponse createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime receivedAt,
        UserBriefResponse receivedBy
) {
}

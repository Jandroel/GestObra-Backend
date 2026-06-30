package com.gestobra.reports.dto;

import com.gestobra.purchases.enums.PurchaseStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PurchasesReportResponse(
        UUID purchaseId,
        String purchaseNumber,
        LocalDate purchaseDate,
        PurchaseStatus status,
        String supplierName,
        UUID projectId,
        String projectName,
        BigDecimal total
) {
}

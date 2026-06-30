package com.gestobra.purchases.dto;

import com.gestobra.purchases.enums.PurchaseStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PurchaseSummaryResponse(
        UUID id,
        String purchaseNumber,
        LocalDate purchaseDate,
        PurchaseStatus status,
        BigDecimal total
) {
}

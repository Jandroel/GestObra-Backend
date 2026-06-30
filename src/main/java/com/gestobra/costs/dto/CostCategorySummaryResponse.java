package com.gestobra.costs.dto;

import java.math.BigDecimal;

public record CostCategorySummaryResponse(
        String category,
        BigDecimal amount,
        BigDecimal percentage
) {
}

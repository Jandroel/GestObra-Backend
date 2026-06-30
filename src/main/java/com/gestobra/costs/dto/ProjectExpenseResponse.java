package com.gestobra.costs.dto;

import com.gestobra.common.dto.UserBriefResponse;
import com.gestobra.costs.enums.ExpenseCategory;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectExpenseResponse(
        UUID id,
        ProjectBriefResponse project,
        ExpenseCategory category,
        String description,
        BigDecimal amount,
        LocalDate expenseDate,
        UserBriefResponse createdBy,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

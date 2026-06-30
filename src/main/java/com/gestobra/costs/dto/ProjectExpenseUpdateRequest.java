package com.gestobra.costs.dto;

import com.gestobra.costs.enums.ExpenseCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjectExpenseUpdateRequest(
        @NotNull(message = "Expense category is required")
        ExpenseCategory category,

        @NotBlank(message = "Expense description is required")
        @Size(max = 500, message = "Expense description must be at most 500 characters")
        String description,

        @NotNull(message = "Expense amount is required")
        @DecimalMin(value = "0.01", message = "Expense amount must be greater than 0")
        BigDecimal amount,

        @NotNull(message = "Expense date is required")
        LocalDate expenseDate
) {
}

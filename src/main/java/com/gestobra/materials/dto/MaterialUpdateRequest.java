package com.gestobra.materials.dto;

import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MaterialUpdateRequest(
        @NotBlank(message = "SKU is required")
        @Size(max = 60, message = "SKU must be at most 60 characters")
        String sku,

        @NotBlank(message = "Material name is required")
        @Size(max = 160, message = "Material name must be at most 160 characters")
        String name,

        @Size(max = 600, message = "Description must be at most 600 characters")
        String description,

        @Size(max = 100, message = "Category must be at most 100 characters")
        String category,

        @NotNull(message = "Unit is required")
        MaterialUnit unit,

        @NotNull(message = "Minimum stock is required")
        @DecimalMin(value = "0.000", message = "Minimum stock cannot be negative")
        BigDecimal minimumStock,

        @NotNull(message = "Reference cost is required")
        @DecimalMin(value = "0.00", message = "Reference cost cannot be negative")
        BigDecimal referenceCost,

        MaterialStatus status
) {
}

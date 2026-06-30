package com.gestobra.projectworkers.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ProjectWorkerFinishRequest(
        @NotNull(message = "End date is required")
        LocalDate endDate
) {
}

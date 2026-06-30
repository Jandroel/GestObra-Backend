package com.gestobra.dailylogs.dto;

import com.gestobra.dailylogs.enums.WeatherType;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record DailyLogUpdateRequest(
        @NotNull(message = "Log date is required")
        LocalDate logDate,

        @NotNull(message = "Weather is required")
        WeatherType weather,

        @Size(max = 1000, message = "Summary must be at most 1000 characters")
        String summary,

        @NotNull(message = "Worker count is required")
        @Min(value = 0, message = "Worker count cannot be negative")
        Integer workerCount,

        @Size(max = 2000, message = "Activities must be at most 2000 characters")
        String activities,

        @Size(max = 1600, message = "Issues must be at most 1600 characters")
        String issues,

        @Size(max = 1200, message = "Materials used must be at most 1200 characters")
        String materialsUsed,

        @Size(max = 1200, message = "Observations must be at most 1200 characters")
        String observations
) {
}

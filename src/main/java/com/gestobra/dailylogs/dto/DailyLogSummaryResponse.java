package com.gestobra.dailylogs.dto;

import com.gestobra.dailylogs.enums.WeatherType;

import java.time.LocalDate;
import java.util.UUID;

public record DailyLogSummaryResponse(
        UUID id,
        UUID projectId,
        String projectName,
        LocalDate logDate,
        WeatherType weather,
        String summary,
        Integer workerCount
) {
}

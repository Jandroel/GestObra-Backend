package com.gestobra.reports.dto;

import com.gestobra.dailylogs.enums.WeatherType;

import java.time.LocalDate;
import java.util.UUID;

public record DailyLogsReportResponse(
        UUID logId,
        UUID projectId,
        String projectCode,
        String projectName,
        LocalDate logDate,
        WeatherType weather,
        String summary,
        Integer workerCount
) {
}

package com.gestobra.dailylogs.dto;

import com.gestobra.common.dto.UserBriefResponse;
import com.gestobra.dailylogs.enums.WeatherType;
import com.gestobra.projectworkers.dto.ProjectBriefResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record DailyLogResponse(
        UUID id,
        ProjectBriefResponse project,
        LocalDate logDate,
        WeatherType weather,
        String summary,
        Integer workerCount,
        String activities,
        String issues,
        String materialsUsed,
        String observations,
        UserBriefResponse createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

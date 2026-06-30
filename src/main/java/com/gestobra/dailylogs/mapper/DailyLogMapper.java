package com.gestobra.dailylogs.mapper;

import com.gestobra.common.mapper.UserBriefMapper;
import com.gestobra.dailylogs.dto.DailyLogResponse;
import com.gestobra.dailylogs.dto.DailyLogSummaryResponse;
import com.gestobra.dailylogs.entity.DailyLog;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;

public final class DailyLogMapper {

    private DailyLogMapper() {
    }

    public static DailyLogResponse toResponse(DailyLog log) {
        return new DailyLogResponse(
                log.getId(),
                ProjectWorkerMapper.toProjectBrief(log.getProject()),
                log.getLogDate(),
                log.getWeather(),
                log.getSummary(),
                log.getWorkerCount(),
                log.getActivities(),
                log.getIssues(),
                log.getMaterialsUsed(),
                log.getObservations(),
                UserBriefMapper.toBrief(log.getCreatedBy()),
                log.getCreatedAt(),
                log.getUpdatedAt()
        );
    }

    public static DailyLogSummaryResponse toSummary(DailyLog log) {
        return new DailyLogSummaryResponse(
                log.getId(),
                log.getProject().getId(),
                log.getProject().getName(),
                log.getLogDate(),
                log.getWeather(),
                log.getSummary(),
                log.getWorkerCount()
        );
    }
}

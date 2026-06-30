package com.gestobra.progress.mapper;

import com.gestobra.common.mapper.UserBriefMapper;
import com.gestobra.progress.dto.ProgressEvidenceResponse;
import com.gestobra.progress.dto.ProgressReportResponse;
import com.gestobra.progress.entity.ProgressEvidence;
import com.gestobra.progress.entity.ProgressReport;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;

import java.util.List;

public final class ProgressReportMapper {

    private ProgressReportMapper() {
    }

    public static ProgressReportResponse toResponse(ProgressReport report, List<ProgressEvidence> evidences) {
        List<ProgressEvidenceResponse> evidenceResponses = evidences == null
                ? List.of()
                : evidences.stream().map(ProgressEvidenceMapper::toResponse).toList();
        return new ProgressReportResponse(
                report.getId(),
                ProjectWorkerMapper.toProjectBrief(report.getProject()),
                report.getReportDate(),
                report.getPercentage(),
                report.getDescription(),
                report.getObservations(),
                report.getStatus(),
                UserBriefMapper.toBrief(report.getCreatedBy()),
                evidenceResponses,
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }
}

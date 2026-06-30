package com.gestobra.progress.dto;

import java.util.List;
import java.util.UUID;

public record ProgressTimelineResponse(
        UUID projectId,
        String projectName,
        Integer currentProgressPercentage,
        List<ProgressReportResponse> reports
) {
}

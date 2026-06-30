package com.gestobra.workers.dto;

import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;

import java.util.UUID;

public record WorkerSummaryResponse(
        UUID id,
        String fullName,
        String documentNumber,
        WorkerTrade trade,
        WorkerStatus status
) {
}

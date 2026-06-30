package com.gestobra.workers.dto;

import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;

import java.util.UUID;

public record WorkerAvailabilityResponse(
        UUID id,
        String fullName,
        WorkerTrade trade,
        WorkerStatus status,
        boolean available
) {
}

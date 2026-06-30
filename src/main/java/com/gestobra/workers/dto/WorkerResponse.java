package com.gestobra.workers.dto;

import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record WorkerResponse(
        UUID id,
        String firstName,
        String lastName,
        String fullName,
        String documentNumber,
        String phone,
        String email,
        WorkerTrade trade,
        BigDecimal dailyRate,
        WorkerStatus status,
        long currentProjectCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

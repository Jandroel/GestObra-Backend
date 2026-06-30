package com.gestobra.workers.mapper;

import com.gestobra.workers.dto.WorkerAvailabilityResponse;
import com.gestobra.workers.dto.WorkerResponse;
import com.gestobra.workers.dto.WorkerSummaryResponse;
import com.gestobra.workers.entity.Worker;

public final class WorkerMapper {

    private WorkerMapper() {
    }

    public static WorkerSummaryResponse toSummary(Worker worker) {
        return new WorkerSummaryResponse(
                worker.getId(),
                fullName(worker),
                worker.getDocumentNumber(),
                worker.getTrade(),
                worker.getStatus()
        );
    }

    public static WorkerResponse toResponse(Worker worker, long currentProjectCount) {
        return new WorkerResponse(
                worker.getId(),
                worker.getFirstName(),
                worker.getLastName(),
                fullName(worker),
                worker.getDocumentNumber(),
                worker.getPhone(),
                worker.getEmail(),
                worker.getTrade(),
                worker.getDailyRate(),
                worker.getStatus(),
                currentProjectCount,
                worker.getCreatedAt(),
                worker.getUpdatedAt()
        );
    }

    public static WorkerAvailabilityResponse toAvailability(Worker worker, long currentProjectCount) {
        return new WorkerAvailabilityResponse(
                worker.getId(),
                fullName(worker),
                worker.getTrade(),
                worker.getStatus(),
                currentProjectCount == 0
        );
    }

    public static String fullName(Worker worker) {
        return "%s %s".formatted(worker.getFirstName(), worker.getLastName()).trim();
    }
}

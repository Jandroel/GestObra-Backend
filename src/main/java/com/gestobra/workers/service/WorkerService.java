package com.gestobra.workers.service;

import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.workers.dto.*;
import com.gestobra.workers.entity.Worker;
import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;
import com.gestobra.workers.mapper.WorkerMapper;
import com.gestobra.workers.repository.WorkerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class WorkerService {

    private final WorkerRepository workerRepository;
    private final ProjectWorkerRepository projectWorkerRepository;

    public WorkerService(WorkerRepository workerRepository, ProjectWorkerRepository projectWorkerRepository) {
        this.workerRepository = workerRepository;
        this.projectWorkerRepository = projectWorkerRepository;
    }

    @Transactional(readOnly = true)
    public Page<WorkerResponse> findAll(String search, WorkerStatus status, WorkerTrade trade, Pageable pageable) {
        return workerRepository.search(normalizeSearch(search), status, trade, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<WorkerAvailabilityResponse> availability(String search, WorkerTrade trade, Pageable pageable) {
        return workerRepository.search(normalizeSearch(search), WorkerStatus.AVAILABLE, trade, pageable)
                .map(worker -> WorkerMapper.toAvailability(worker, activeProjectCount(worker.getId())));
    }

    @Transactional(readOnly = true)
    public WorkerResponse findById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public WorkerResponse create(WorkerRequest request) {
        validateDocumentIsAvailable(request.documentNumber(), null);
        Worker worker = new Worker();
        apply(worker, request.firstName(), request.lastName(), request.documentNumber(), request.phone(),
                request.email(), request.trade(), request.dailyRate(), request.status());
        return toResponse(workerRepository.save(worker));
    }

    @Transactional
    public WorkerResponse update(UUID id, WorkerUpdateRequest request) {
        Worker worker = findEntity(id);
        validateDocumentIsAvailable(request.documentNumber(), worker.getId());
        apply(worker, request.firstName(), request.lastName(), request.documentNumber(), request.phone(),
                request.email(), request.trade(), request.dailyRate(), request.status());
        return toResponse(workerRepository.save(worker));
    }

    @Transactional
    public WorkerResponse updateStatus(UUID id, WorkerStatusUpdateRequest request) {
        Worker worker = findEntity(id);
        worker.setStatus(request.status());
        return toResponse(workerRepository.save(worker));
    }

    @Transactional
    public void softDelete(UUID id) {
        Worker worker = findEntity(id);
        worker.setStatus(WorkerStatus.INACTIVE);
        workerRepository.save(worker);
    }

    public Worker findEntity(UUID id) {
        return workerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found"));
    }

    private void apply(Worker worker,
                       String firstName,
                       String lastName,
                       String documentNumber,
                       String phone,
                       String email,
                       WorkerTrade trade,
                       java.math.BigDecimal dailyRate,
                       WorkerStatus status) {
        worker.setFirstName(firstName.trim());
        worker.setLastName(lastName.trim());
        worker.setDocumentNumber(documentNumber.trim());
        worker.setPhone(normalizeOptional(phone));
        worker.setEmail(normalizeOptional(email));
        worker.setTrade(trade);
        worker.setDailyRate(dailyRate);
        worker.setStatus(status == null ? WorkerStatus.AVAILABLE : status);
    }

    private WorkerResponse toResponse(Worker worker) {
        return WorkerMapper.toResponse(worker, activeProjectCount(worker.getId()));
    }

    private long activeProjectCount(UUID workerId) {
        return projectWorkerRepository.countByWorkerIdAndStatus(workerId, AssignmentStatus.ACTIVE);
    }

    private void validateDocumentIsAvailable(String documentNumber, UUID currentWorkerId) {
        boolean exists = workerRepository.existsByDocumentNumberIgnoreCase(documentNumber.trim());
        if (!exists) {
            return;
        }
        if (currentWorkerId == null || !workerRepository.findById(currentWorkerId)
                .map(worker -> documentNumber.trim().equalsIgnoreCase(worker.getDocumentNumber()))
                .orElse(false)) {
            throw new ConflictException("Worker document number is already registered");
        }
    }

    private String normalizeSearch(String value) {
        String normalized = normalizeOptional(value);
        return normalized == null ? null : normalized;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

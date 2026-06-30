package com.gestobra.workers.service;

import com.gestobra.common.exception.ConflictException;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.workers.dto.WorkerRequest;
import com.gestobra.workers.dto.WorkerStatusUpdateRequest;
import com.gestobra.workers.entity.Worker;
import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;
import com.gestobra.workers.repository.WorkerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkerServiceTest {

    @Mock
    WorkerRepository workerRepository;

    @Mock
    ProjectWorkerRepository projectWorkerRepository;

    @InjectMocks
    WorkerService workerService;

    @Test
    void shouldCreateValidWorker() {
        WorkerRequest request = request("W-1001");
        when(workerRepository.existsByDocumentNumberIgnoreCase("W-1001")).thenReturn(false);
        when(workerRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = workerService.create(request);

        assertThat(response.fullName()).isEqualTo("Pedro Castillo");
        assertThat(response.status()).isEqualTo(WorkerStatus.AVAILABLE);
    }

    @Test
    void shouldBlockDuplicatedDocument() {
        WorkerRequest request = request("W-1001");
        when(workerRepository.existsByDocumentNumberIgnoreCase("W-1001")).thenReturn(true);

        assertThatThrownBy(() -> workerService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Worker document number is already registered");
    }

    @Test
    void shouldChangeStatus() {
        UUID id = UUID.randomUUID();
        Worker worker = new Worker();
        worker.setId(id);
        worker.setFirstName("Pedro");
        worker.setLastName("Castillo");
        worker.setDocumentNumber("W-1001");
        worker.setTrade(WorkerTrade.MASTER_BUILDER);
        worker.setDailyRate(BigDecimal.valueOf(180));
        worker.setStatus(WorkerStatus.AVAILABLE);
        when(workerRepository.findById(id)).thenReturn(Optional.of(worker));
        when(workerRepository.save(worker)).thenReturn(worker);

        var response = workerService.updateStatus(id, new WorkerStatusUpdateRequest(WorkerStatus.INACTIVE));

        assertThat(response.status()).isEqualTo(WorkerStatus.INACTIVE);
    }

    private WorkerRequest request(String documentNumber) {
        return new WorkerRequest(
                "Pedro",
                "Castillo",
                documentNumber,
                "+51 900 000 000",
                "worker@demo.demo",
                WorkerTrade.MASTER_BUILDER,
                BigDecimal.valueOf(180),
                WorkerStatus.AVAILABLE
        );
    }
}

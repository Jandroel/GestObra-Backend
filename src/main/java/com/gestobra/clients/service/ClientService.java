package com.gestobra.clients.service;

import com.gestobra.clients.dto.ClientRequest;
import com.gestobra.clients.dto.ClientResponse;
import com.gestobra.clients.dto.ClientStatusUpdateRequest;
import com.gestobra.clients.entity.Client;
import com.gestobra.clients.enums.ClientStatus;
import com.gestobra.clients.mapper.ClientMapper;
import com.gestobra.clients.repository.ClientRepository;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.projects.dto.ProjectResponse;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.mapper.ProjectMapper;
import com.gestobra.projects.repository.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private static final List<ProjectStatus> ACTIVE_PROJECT_STATUSES = List.of(
            ProjectStatus.PLANNED,
            ProjectStatus.IN_PROGRESS,
            ProjectStatus.PAUSED
    );

    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final ProjectWorkerRepository projectWorkerRepository;

    public ClientService(ClientRepository clientRepository,
                         ProjectRepository projectRepository,
                         ProjectWorkerRepository projectWorkerRepository) {
        this.clientRepository = clientRepository;
        this.projectRepository = projectRepository;
        this.projectWorkerRepository = projectWorkerRepository;
    }

    @Transactional(readOnly = true)
    public Page<ClientResponse> findAll(String search, ClientStatus status, Pageable pageable) {
        return clientRepository.search(normalizeSearch(search), status, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(UUID id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        validateDocumentIsAvailable(request.documentNumber(), null);
        Client client = new Client();
        apply(client, request);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse update(UUID id, ClientRequest request) {
        Client client = findEntity(id);
        validateDocumentIsAvailable(request.documentNumber(), client.getId());
        apply(client, request);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse updateStatus(UUID id, ClientStatusUpdateRequest request) {
        Client client = findEntity(id);
        client.setStatus(request.status());
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public void softDelete(UUID id) {
        Client client = findEntity(id);
        client.setStatus(ClientStatus.INACTIVE);
        clientRepository.save(client);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> findProjects(UUID clientId, Pageable pageable) {
        findEntity(clientId);
        return projectRepository.search(null, null, null, clientId, null, null, null, pageable)
                .map(project -> ProjectMapper.toResponse(
                        project,
                        projectWorkerRepository.countByProjectIdAndStatus(project.getId(), AssignmentStatus.ACTIVE),
                        0,
                        0
                ));
    }

    public Client findEntity(UUID id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
    }

    private void apply(Client client, ClientRequest request) {
        client.setName(request.name().trim());
        client.setDocumentNumber(normalizeOptional(request.documentNumber()));
        client.setEmail(normalizeOptional(request.email()));
        client.setPhone(normalizeOptional(request.phone()));
        client.setAddress(normalizeOptional(request.address()));
        client.setContactName(normalizeOptional(request.contactName()));
        client.setStatus(request.status() == null ? ClientStatus.ACTIVE : request.status());
    }

    private ClientResponse toResponse(Client client) {
        long total = projectRepository.countByClientId(client.getId());
        long active = projectRepository.countByClientIdAndStatusIn(client.getId(), ACTIVE_PROJECT_STATUSES);
        return ClientMapper.toResponse(client, total, active);
    }

    private void validateDocumentIsAvailable(String documentNumber, UUID currentClientId) {
        String normalized = normalizeOptional(documentNumber);
        if (normalized == null) {
            return;
        }
        boolean exists = clientRepository.existsByDocumentNumberIgnoreCase(normalized);
        if (!exists) {
            return;
        }
        if (currentClientId == null || !clientRepository.findById(currentClientId)
                .map(client -> normalized.equalsIgnoreCase(client.getDocumentNumber()))
                .orElse(false)) {
            throw new ConflictException("Client document number is already registered");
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

package com.gestobra.clients.controller;

import com.gestobra.clients.dto.ClientRequest;
import com.gestobra.clients.dto.ClientResponse;
import com.gestobra.clients.dto.ClientStatusUpdateRequest;
import com.gestobra.clients.enums.ClientStatus;
import com.gestobra.clients.service.ClientService;
import com.gestobra.common.pagination.PageResponse;
import com.gestobra.common.response.ApiResponse;
import com.gestobra.projects.dto.ProjectResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<ClientResponse>>> findAll(@RequestParam(required = false) String search,
                                                                             @RequestParam(required = false) ClientStatus status,
                                                                             @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Clients retrieved successfully",
                PageResponse.from(clientService.findAll(search, status, pageable))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<ClientResponse>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Client retrieved successfully", clientService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ClientResponse>> create(@Valid @RequestBody ClientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Client created successfully", clientService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ClientResponse>> update(@PathVariable UUID id,
                                                              @Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Client updated successfully", clientService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ClientResponse>> updateStatus(@PathVariable UUID id,
                                                                    @Valid @RequestBody ClientStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200, "Client status updated successfully", clientService.updateStatus(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        clientService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Client disabled successfully", null));
    }

    @GetMapping("/{id}/projects")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SUPERVISOR')")
    public ResponseEntity<ApiResponse<PageResponse<ProjectResponse>>> findProjects(@PathVariable UUID id,
                                                                                   @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Client projects retrieved successfully",
                PageResponse.from(clientService.findProjects(id, pageable))));
    }
}

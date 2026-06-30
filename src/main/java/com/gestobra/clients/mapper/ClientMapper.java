package com.gestobra.clients.mapper;

import com.gestobra.clients.dto.ClientResponse;
import com.gestobra.clients.dto.ClientSummaryResponse;
import com.gestobra.clients.entity.Client;

public final class ClientMapper {

    private ClientMapper() {
    }

    public static ClientSummaryResponse toSummary(Client client) {
        return new ClientSummaryResponse(
                client.getId(),
                client.getName(),
                client.getDocumentNumber(),
                client.getEmail(),
                client.getPhone(),
                client.getStatus()
        );
    }

    public static ClientResponse toResponse(Client client, long projectCount, long activeProjectCount) {
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getDocumentNumber(),
                client.getEmail(),
                client.getPhone(),
                client.getAddress(),
                client.getContactName(),
                client.getStatus(),
                projectCount,
                activeProjectCount,
                client.getCreatedAt(),
                client.getUpdatedAt()
        );
    }
}

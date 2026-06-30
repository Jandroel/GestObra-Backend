package com.gestobra.clients.dto;

import com.gestobra.clients.enums.ClientStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClientResponse(
        UUID id,
        String name,
        String documentNumber,
        String email,
        String phone,
        String address,
        String contactName,
        ClientStatus status,
        long projectCount,
        long activeProjectCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

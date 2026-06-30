package com.gestobra.clients.dto;

import com.gestobra.clients.enums.ClientStatus;

import java.util.UUID;

public record ClientSummaryResponse(
        UUID id,
        String name,
        String documentNumber,
        String email,
        String phone,
        ClientStatus status
) {
}

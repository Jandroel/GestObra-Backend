package com.gestobra.clients.dto;

import com.gestobra.clients.enums.ClientStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank(message = "Client name is required")
        @Size(max = 160, message = "Client name must be at most 160 characters")
        String name,

        @Size(max = 40, message = "Document number must be at most 40 characters")
        String documentNumber,

        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @Size(max = 40, message = "Phone must be at most 40 characters")
        String phone,

        @Size(max = 240, message = "Address must be at most 240 characters")
        String address,

        @Size(max = 120, message = "Contact name must be at most 120 characters")
        String contactName,

        ClientStatus status
) {
}

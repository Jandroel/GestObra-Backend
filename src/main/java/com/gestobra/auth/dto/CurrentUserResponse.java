package com.gestobra.auth.dto;

import java.util.Set;
import java.util.UUID;

public record CurrentUserResponse(
        UUID id,
        String fullName,
        String email,
        Set<String> roles,
        Set<String> permissions
) {
}

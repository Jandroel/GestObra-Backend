package com.gestobra.projects.dto;

import java.util.Set;
import java.util.UUID;

public record ResponsibleUserSummaryResponse(
        UUID id,
        String fullName,
        String email,
        Set<String> roles
) {
}

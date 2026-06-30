package com.gestobra.common.dto;

import java.util.UUID;

public record UserBriefResponse(
        UUID id,
        String fullName,
        String email
) {
}

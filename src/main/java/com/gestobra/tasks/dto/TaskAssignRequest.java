package com.gestobra.tasks.dto;

import java.util.UUID;

public record TaskAssignRequest(
        UUID assignedToUserId
) {
}

package com.gestobra.dashboard.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record RecentActivityResponse(
        String type,
        String title,
        String description,
        UUID relatedId,
        LocalDateTime activityAt
) {
}

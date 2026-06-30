package com.gestobra.projectworkers.dto;

import com.gestobra.projects.enums.ProjectStatus;

import java.util.UUID;

public record ProjectBriefResponse(
        UUID id,
        String code,
        String name,
        ProjectStatus status
) {
}

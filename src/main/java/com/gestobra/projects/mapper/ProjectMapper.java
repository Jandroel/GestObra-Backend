package com.gestobra.projects.mapper;

import com.gestobra.clients.mapper.ClientMapper;
import com.gestobra.projects.dto.ProjectResponse;
import com.gestobra.projects.dto.ProjectSummaryResponse;
import com.gestobra.projects.dto.ResponsibleUserSummaryResponse;
import com.gestobra.projects.entity.Project;
import com.gestobra.roles.entity.Role;
import com.gestobra.users.entity.User;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static ProjectResponse toResponse(Project project, long workerCount, long activeTaskCount, long overdueTaskCount) {
        return new ProjectResponse(
                project.getId(),
                project.getCode(),
                project.getName(),
                project.getDescription(),
                project.getLocation(),
                ClientMapper.toSummary(project.getClient()),
                toResponsibleUser(project.getResponsibleUser()),
                project.getStartDate(),
                project.getEndDate(),
                project.getEstimatedBudget(),
                project.getActualCost(),
                project.getProgressPercentage(),
                project.getStatus(),
                project.getPriority(),
                workerCount,
                activeTaskCount,
                overdueTaskCount,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public static ProjectSummaryResponse toSummary(Project project, long workerCount, long activeTasks, long overdueTasks) {
        BigDecimal remainingBudget = project.getEstimatedBudget().subtract(project.getActualCost());
        return new ProjectSummaryResponse(
                project.getId(),
                project.getCode(),
                project.getName(),
                project.getStatus(),
                project.getProgressPercentage(),
                project.getEstimatedBudget(),
                project.getActualCost(),
                remainingBudget,
                workerCount,
                activeTasks,
                overdueTasks
        );
    }

    public static ResponsibleUserSummaryResponse toResponsibleUser(User user) {
        if (user == null) {
            return null;
        }
        return new ResponsibleUserSummaryResponse(
                user.getId(),
                "%s %s".formatted(user.getFirstName(), user.getLastName()).trim(),
                user.getEmail(),
                roleNames(user)
        );
    }

    private static Set<String> roleNames(User user) {
        return user.getRoles().stream()
                .map(Role::getName)
                .map(Enum::name)
                .collect(Collectors.toSet());
    }
}

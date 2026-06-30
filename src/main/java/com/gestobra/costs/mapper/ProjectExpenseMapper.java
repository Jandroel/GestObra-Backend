package com.gestobra.costs.mapper;

import com.gestobra.common.mapper.UserBriefMapper;
import com.gestobra.costs.dto.ProjectExpenseResponse;
import com.gestobra.costs.entity.ProjectExpense;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;

public final class ProjectExpenseMapper {

    private ProjectExpenseMapper() {
    }

    public static ProjectExpenseResponse toResponse(ProjectExpense expense) {
        return new ProjectExpenseResponse(
                expense.getId(),
                ProjectWorkerMapper.toProjectBrief(expense.getProject()),
                expense.getCategory(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getExpenseDate(),
                UserBriefMapper.toBrief(expense.getCreatedBy()),
                expense.isActive(),
                expense.getCreatedAt(),
                expense.getUpdatedAt()
        );
    }
}

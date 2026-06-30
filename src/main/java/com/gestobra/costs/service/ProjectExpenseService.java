package com.gestobra.costs.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ResourceNotFoundException;
import com.gestobra.costs.dto.ProjectExpenseRequest;
import com.gestobra.costs.dto.ProjectExpenseResponse;
import com.gestobra.costs.dto.ProjectExpenseUpdateRequest;
import com.gestobra.costs.entity.ProjectExpense;
import com.gestobra.costs.enums.ExpenseCategory;
import com.gestobra.costs.mapper.ProjectExpenseMapper;
import com.gestobra.costs.repository.ProjectExpenseRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ProjectExpenseService {

    private final ProjectExpenseRepository projectExpenseRepository;
    private final ProjectRepository projectRepository;
    private final ProjectCostService projectCostService;

    public ProjectExpenseService(ProjectExpenseRepository projectExpenseRepository,
                                 ProjectRepository projectRepository,
                                 ProjectCostService projectCostService) {
        this.projectExpenseRepository = projectExpenseRepository;
        this.projectRepository = projectRepository;
        this.projectCostService = projectCostService;
    }

    @Transactional(readOnly = true)
    public Page<ProjectExpenseResponse> findAll(String search,
                                                UUID projectId,
                                                ExpenseCategory category,
                                                LocalDate dateFrom,
                                                LocalDate dateTo,
                                                UUID createdBy,
                                                Pageable pageable) {
        return projectExpenseRepository.search(normalizeOptional(search), projectId, category, dateFrom, dateTo, createdBy, pageable)
                .map(ProjectExpenseMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProjectExpenseResponse findById(UUID id) {
        return ProjectExpenseMapper.toResponse(findEntity(id));
    }

    @Transactional
    public ProjectExpenseResponse create(UUID projectId, ProjectExpenseRequest request, User createdBy, boolean admin) {
        Project project = findProject(projectId);
        ensureProjectAcceptsExpenses(project, admin);
        validateAmount(request.amount());
        ProjectExpense expense = new ProjectExpense();
        expense.setProject(project);
        expense.setCreatedBy(createdBy);
        apply(expense, request.category(), request.description(), request.amount(), request.expenseDate());
        ProjectExpense saved = projectExpenseRepository.save(expense);
        projectCostService.refreshProjectActualCost(projectId);
        return ProjectExpenseMapper.toResponse(saved);
    }

    @Transactional
    public ProjectExpenseResponse update(UUID id, ProjectExpenseUpdateRequest request, boolean admin) {
        ProjectExpense expense = findEntity(id);
        ensureProjectAcceptsExpenses(expense.getProject(), admin);
        validateAmount(request.amount());
        apply(expense, request.category(), request.description(), request.amount(), request.expenseDate());
        ProjectExpense saved = projectExpenseRepository.save(expense);
        projectCostService.refreshProjectActualCost(expense.getProject().getId());
        return ProjectExpenseMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        ProjectExpense expense = findEntity(id);
        expense.setActive(false);
        expense.setDeletedAt(LocalDateTime.now());
        projectExpenseRepository.save(expense);
        projectCostService.refreshProjectActualCost(expense.getProject().getId());
    }

    public ProjectExpense findEntity(UUID id) {
        ProjectExpense expense = projectExpenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project expense not found"));
        if (!expense.isActive()) {
            throw new ResourceNotFoundException("Project expense not found");
        }
        return expense;
    }

    private void apply(ProjectExpense expense,
                       ExpenseCategory category,
                       String description,
                       BigDecimal amount,
                       LocalDate expenseDate) {
        expense.setCategory(category);
        expense.setDescription(description.trim());
        expense.setAmount(amount);
        expense.setExpenseDate(expenseDate);
    }

    private Project findProject(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private void ensureProjectAcceptsExpenses(Project project, boolean admin) {
        if (!admin && (project.getStatus() == ProjectStatus.COMPLETED || project.getStatus() == ProjectStatus.CANCELLED)) {
            throw new BusinessRuleException("Project does not allow expense changes in its current status");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Expense amount must be greater than 0");
        }
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

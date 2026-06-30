package com.gestobra.costs.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.costs.dto.ProjectExpenseRequest;
import com.gestobra.costs.dto.ProjectExpenseUpdateRequest;
import com.gestobra.costs.entity.ProjectExpense;
import com.gestobra.costs.enums.ExpenseCategory;
import com.gestobra.costs.repository.ProjectExpenseRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.users.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectExpenseServiceTest {

    @Mock
    ProjectExpenseRepository projectExpenseRepository;

    @Mock
    ProjectRepository projectRepository;

    @Mock
    ProjectCostService projectCostService;

    @InjectMocks
    ProjectExpenseService projectExpenseService;

    @Test
    void shouldCreateExpenseAndRefreshProjectCost() {
        UUID projectId = UUID.randomUUID();
        Project project = project(projectId, ProjectStatus.IN_PROGRESS);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(projectExpenseRepository.save(any())).thenAnswer(invocation -> {
            ProjectExpense expense = invocation.getArgument(0);
            expense.setId(UUID.randomUUID());
            return expense;
        });

        var response = projectExpenseService.create(projectId, request(BigDecimal.valueOf(150)), user(), false);

        assertThat(response.category()).isEqualTo(ExpenseCategory.TRANSPORT);
        assertThat(response.description()).isEqualTo("Material delivery");
        assertThat(response.amount()).isEqualByComparingTo(BigDecimal.valueOf(150));
        verify(projectCostService).refreshProjectActualCost(projectId);
    }

    @Test
    void shouldRejectInvalidAmount() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.IN_PROGRESS)));

        assertThatThrownBy(() -> projectExpenseService.create(projectId, request(BigDecimal.ZERO), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Expense amount must be greater than 0");
    }

    @Test
    void shouldBlockNonAdminOnClosedProject() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId, ProjectStatus.COMPLETED)));

        assertThatThrownBy(() -> projectExpenseService.create(projectId, request(BigDecimal.TEN), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Project does not allow expense changes in its current status");
    }

    @Test
    void shouldUpdateExpenseAndRefreshProjectCost() {
        UUID expenseId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        ProjectExpense expense = expense(expenseId, project(projectId, ProjectStatus.IN_PROGRESS));
        when(projectExpenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));
        when(projectExpenseRepository.save(expense)).thenReturn(expense);

        var response = projectExpenseService.update(expenseId, new ProjectExpenseUpdateRequest(
                ExpenseCategory.SERVICE,
                "Waste removal",
                BigDecimal.valueOf(90),
                LocalDate.of(2026, 6, 22)
        ), false);

        assertThat(response.category()).isEqualTo(ExpenseCategory.SERVICE);
        assertThat(response.amount()).isEqualByComparingTo(BigDecimal.valueOf(90));
        verify(projectCostService).refreshProjectActualCost(projectId);
    }

    @Test
    void shouldSoftDeleteExpense() {
        UUID expenseId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        ProjectExpense expense = expense(expenseId, project(projectId, ProjectStatus.IN_PROGRESS));
        when(projectExpenseRepository.findById(expenseId)).thenReturn(Optional.of(expense));

        projectExpenseService.delete(expenseId);

        ArgumentCaptor<ProjectExpense> captor = ArgumentCaptor.forClass(ProjectExpense.class);
        verify(projectExpenseRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
        assertThat(captor.getValue().getDeletedAt()).isNotNull();
        verify(projectCostService).refreshProjectActualCost(projectId);
    }

    private ProjectExpenseRequest request(BigDecimal amount) {
        return new ProjectExpenseRequest(
                ExpenseCategory.TRANSPORT,
                " Material delivery ",
                amount,
                LocalDate.of(2026, 6, 21)
        );
    }

    private Project project(UUID id, ProjectStatus status) {
        Project project = new Project();
        project.setId(id);
        project.setCode("PRJ-1");
        project.setName("Demo project");
        project.setStatus(status);
        return project;
    }

    private ProjectExpense expense(UUID id, Project project) {
        ProjectExpense expense = new ProjectExpense();
        expense.setId(id);
        expense.setProject(project);
        expense.setCategory(ExpenseCategory.TRANSPORT);
        expense.setDescription("Material delivery");
        expense.setAmount(BigDecimal.valueOf(120));
        expense.setExpenseDate(LocalDate.of(2026, 6, 21));
        return expense;
    }

    private User user() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("Manager");
        user.setLastName("User");
        user.setEmail("manager@gestobra.demo");
        return user;
    }
}

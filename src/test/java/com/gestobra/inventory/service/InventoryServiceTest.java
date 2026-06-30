package com.gestobra.inventory.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.inventory.dto.InventoryAdjustmentRequest;
import com.gestobra.inventory.dto.InventoryOutRequest;
import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.repository.MaterialRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.projects.service.ProjectService;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.users.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    InventoryMovementRepository movementRepository;

    @Mock
    MaterialRepository materialRepository;

    @Mock
    ProjectRepository projectRepository;

    @Mock
    PurchaseRepository purchaseRepository;

    @Mock
    ProjectService projectService;

    @InjectMocks
    InventoryService inventoryService;

    @Test
    void shouldRegisterOutputAndDecreaseStock() {
        UUID materialId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Material material = material(materialId, BigDecimal.TEN);
        Project project = project(projectId);
        when(materialRepository.findById(materialId)).thenReturn(Optional.of(material));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(movementRepository.save(any())).thenAnswer(invocation -> {
            InventoryMovement movement = invocation.getArgument(0);
            movement.setId(UUID.randomUUID());
            return movement;
        });

        var response = inventoryService.registerOut(
                new InventoryOutRequest(materialId, projectId, BigDecimal.valueOf(4), BigDecimal.valueOf(2), "Project output", LocalDate.of(2026, 6, 20)),
                user(),
                false
        );

        assertThat(response.type()).isEqualTo(InventoryMovementType.OUT);
        assertThat(response.stockBefore()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(response.stockAfter()).isEqualByComparingTo(BigDecimal.valueOf(6));
        assertThat(material.getCurrentStock()).isEqualByComparingTo(BigDecimal.valueOf(6));
    }

    @Test
    void shouldRejectNegativeStock() {
        UUID materialId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        when(materialRepository.findById(materialId)).thenReturn(Optional.of(material(materialId, BigDecimal.ONE)));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project(projectId)));

        assertThatThrownBy(() -> inventoryService.registerOut(
                new InventoryOutRequest(materialId, projectId, BigDecimal.valueOf(2), BigDecimal.ONE, "Project output", LocalDate.of(2026, 6, 20)),
                user(),
                false
        ))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Inventory movement would produce negative stock");
    }

    @Test
    void shouldRequireReasonForAdjustment() {
        UUID materialId = UUID.randomUUID();
        when(materialRepository.findById(materialId)).thenReturn(Optional.of(material(materialId, BigDecimal.TEN)));

        assertThatThrownBy(() -> inventoryService.registerAdjustment(
                new InventoryAdjustmentRequest(materialId, BigDecimal.valueOf(5), BigDecimal.ONE, " ", LocalDate.of(2026, 6, 20)),
                user(),
                false
        ))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Reason is required for ADJUSTMENT movements");
    }

    private Material material(UUID id, BigDecimal stock) {
        Material material = new Material();
        material.setId(id);
        material.setSku("MAT-001");
        material.setName("Cemento");
        material.setUnit(MaterialUnit.BAG);
        material.setCurrentStock(stock);
        material.setMinimumStock(BigDecimal.ONE);
        material.setReferenceCost(BigDecimal.ONE);
        material.setStatus(MaterialStatus.ACTIVE);
        return material;
    }

    private Project project(UUID id) {
        Project project = new Project();
        project.setId(id);
        project.setCode("PRJ-1");
        project.setName("Demo project");
        project.setStatus(ProjectStatus.IN_PROGRESS);
        return project;
    }

    private User user() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("Warehouse");
        user.setLastName("User");
        user.setEmail("warehouse@gestobra.demo");
        return user;
    }
}

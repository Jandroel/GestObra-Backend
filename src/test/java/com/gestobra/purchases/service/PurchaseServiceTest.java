package com.gestobra.purchases.service;

import com.gestobra.common.exception.BusinessRuleException;
import com.gestobra.common.exception.ConflictException;
import com.gestobra.inventory.service.InventoryService;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.service.MaterialService;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.purchases.dto.PurchaseItemRequest;
import com.gestobra.purchases.dto.PurchaseReceiveRequest;
import com.gestobra.purchases.dto.PurchaseRequest;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.entity.PurchaseItem;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.suppliers.entity.Supplier;
import com.gestobra.suppliers.enums.SupplierStatus;
import com.gestobra.suppliers.service.SupplierService;
import com.gestobra.users.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {

    @Mock
    PurchaseRepository purchaseRepository;

    @Mock
    SupplierService supplierService;

    @Mock
    ProjectRepository projectRepository;

    @Mock
    MaterialService materialService;

    @Mock
    InventoryService inventoryService;

    @InjectMocks
    PurchaseService purchaseService;

    @Test
    void shouldCreatePurchaseAndCalculateTotals() {
        UUID supplierId = UUID.randomUUID();
        UUID materialId = UUID.randomUUID();
        when(purchaseRepository.existsByPurchaseNumberIgnoreCase("PUR-1")).thenReturn(false);
        when(supplierService.findEntity(supplierId)).thenReturn(supplier(supplierId, SupplierStatus.ACTIVE));
        when(materialService.findEntity(materialId)).thenReturn(material(materialId, MaterialStatus.ACTIVE));
        when(purchaseRepository.save(any())).thenAnswer(invocation -> {
            Purchase purchase = invocation.getArgument(0);
            purchase.setId(UUID.randomUUID());
            return purchase;
        });

        var response = purchaseService.create(request(supplierId, materialId, PurchaseStatus.ORDERED), user(), false);

        assertThat(response.purchaseNumber()).isEqualTo("PUR-1");
        assertThat(response.subtotal()).isEqualByComparingTo(BigDecimal.valueOf(200));
        assertThat(response.total()).isEqualByComparingTo(BigDecimal.valueOf(236));
        assertThat(response.items()).hasSize(1);
    }

    @Test
    void shouldBlockDuplicatedPurchaseNumber() {
        UUID supplierId = UUID.randomUUID();
        UUID materialId = UUID.randomUUID();
        when(purchaseRepository.existsByPurchaseNumberIgnoreCase("PUR-1")).thenReturn(true);

        assertThatThrownBy(() -> purchaseService.create(request(supplierId, materialId, PurchaseStatus.ORDERED), user(), false))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Purchase number is already registered");
    }

    @Test
    void shouldRejectInactiveSupplier() {
        UUID supplierId = UUID.randomUUID();
        UUID materialId = UUID.randomUUID();
        when(purchaseRepository.existsByPurchaseNumberIgnoreCase("PUR-1")).thenReturn(false);
        when(supplierService.findEntity(supplierId)).thenReturn(supplier(supplierId, SupplierStatus.INACTIVE));

        assertThatThrownBy(() -> purchaseService.create(request(supplierId, materialId, PurchaseStatus.ORDERED), user(), false))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Inactive supplier cannot be used in new purchases");
    }

    @Test
    void shouldReceiveOrderedPurchaseAndCreateInventoryMovements() {
        UUID purchaseId = UUID.randomUUID();
        Purchase purchase = purchase(purchaseId, PurchaseStatus.ORDERED);
        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(purchase)).thenReturn(purchase);

        var response = purchaseService.receive(purchaseId, new PurchaseReceiveRequest("Delivered complete"), user());

        assertThat(response.status()).isEqualTo(PurchaseStatus.RECEIVED);
        assertThat(purchase.getReceivedAt()).isNotNull();
        verify(inventoryService).registerFromPurchase(any(), any(), any(), any(), any());
    }

    @Test
    void shouldRejectReceivingDraftPurchase() {
        UUID purchaseId = UUID.randomUUID();
        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(purchase(purchaseId, PurchaseStatus.DRAFT)));

        assertThatThrownBy(() -> purchaseService.receive(purchaseId, new PurchaseReceiveRequest(null), user()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Only ordered purchases can be received");
    }

    private PurchaseRequest request(UUID supplierId, UUID materialId, PurchaseStatus status) {
        return new PurchaseRequest(
                supplierId,
                null,
                "PUR-1",
                LocalDate.of(2026, 6, 20),
                BigDecimal.valueOf(36),
                "Demo purchase",
                status,
                List.of(new PurchaseItemRequest(materialId, "Cemento", BigDecimal.valueOf(10), BigDecimal.valueOf(20)))
        );
    }

    private Purchase purchase(UUID id, PurchaseStatus status) {
        Material material = material(UUID.randomUUID(), MaterialStatus.ACTIVE);
        Supplier supplier = supplier(UUID.randomUUID(), SupplierStatus.ACTIVE);
        Purchase purchase = new Purchase();
        purchase.setId(id);
        purchase.setSupplier(supplier);
        purchase.setPurchaseNumber("PUR-1");
        purchase.setPurchaseDate(LocalDate.of(2026, 6, 20));
        purchase.setStatus(status);
        purchase.setTax(BigDecimal.valueOf(36));
        purchase.setSubtotal(BigDecimal.valueOf(200));
        purchase.setTotal(BigDecimal.valueOf(236));
        PurchaseItem item = new PurchaseItem();
        item.setMaterial(material);
        item.setDescription("Cemento");
        item.setQuantity(BigDecimal.valueOf(10));
        item.setUnitCost(BigDecimal.valueOf(20));
        item.setTotal(BigDecimal.valueOf(200));
        purchase.addItem(item);
        return purchase;
    }

    private Supplier supplier(UUID id, SupplierStatus status) {
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setName("Ferreteria Demo");
        supplier.setDocumentNumber("SUP-001");
        supplier.setStatus(status);
        return supplier;
    }

    private Material material(UUID id, MaterialStatus status) {
        Material material = new Material();
        material.setId(id);
        material.setSku("MAT-001");
        material.setName("Cemento");
        material.setUnit(MaterialUnit.BAG);
        material.setCurrentStock(BigDecimal.ZERO);
        material.setMinimumStock(BigDecimal.ONE);
        material.setReferenceCost(BigDecimal.valueOf(20));
        material.setStatus(status);
        return material;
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

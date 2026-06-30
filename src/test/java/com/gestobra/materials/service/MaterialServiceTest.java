package com.gestobra.materials.service;

import com.gestobra.common.exception.ConflictException;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.dto.MaterialRequest;
import com.gestobra.materials.dto.MaterialStatusUpdateRequest;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.repository.MaterialRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock
    MaterialRepository materialRepository;

    @Mock
    InventoryMovementRepository inventoryMovementRepository;

    @InjectMocks
    MaterialService materialService;

    @Test
    void shouldCreateValidMaterial() {
        when(materialRepository.existsBySkuIgnoreCase("MAT-001")).thenReturn(false);
        when(materialRepository.save(any())).thenAnswer(invocation -> {
            Material material = invocation.getArgument(0);
            material.setId(UUID.randomUUID());
            return material;
        });
        when(inventoryMovementRepository.findTopByMaterialIdOrderByCreatedAtDesc(any())).thenReturn(Optional.empty());

        var response = materialService.create(request("MAT-001"));

        assertThat(response.sku()).isEqualTo("MAT-001");
        assertThat(response.status()).isEqualTo(MaterialStatus.ACTIVE);
        assertThat(response.currentStock()).isEqualByComparingTo(BigDecimal.ZERO);
        verify(materialRepository).save(any(Material.class));
    }

    @Test
    void shouldBlockDuplicatedSku() {
        when(materialRepository.existsBySkuIgnoreCase("MAT-001")).thenReturn(true);

        assertThatThrownBy(() -> materialService.create(request("MAT-001")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Material SKU is already registered");
    }

    @Test
    void shouldChangeStatus() {
        UUID id = UUID.randomUUID();
        Material material = material(id);
        when(materialRepository.findById(id)).thenReturn(Optional.of(material));
        when(materialRepository.save(material)).thenReturn(material);
        when(inventoryMovementRepository.findTopByMaterialIdOrderByCreatedAtDesc(id)).thenReturn(Optional.empty());

        var response = materialService.updateStatus(id, new MaterialStatusUpdateRequest(MaterialStatus.INACTIVE));

        assertThat(response.status()).isEqualTo(MaterialStatus.INACTIVE);
    }

    private MaterialRequest request(String sku) {
        return new MaterialRequest(
                sku,
                "Cemento Portland",
                "Bolsa de cemento",
                "Cementos",
                MaterialUnit.BAG,
                BigDecimal.valueOf(20),
                BigDecimal.valueOf(32.50),
                MaterialStatus.ACTIVE
        );
    }

    private Material material(UUID id) {
        Material material = new Material();
        material.setId(id);
        material.setSku("MAT-001");
        material.setName("Cemento Portland");
        material.setUnit(MaterialUnit.BAG);
        material.setMinimumStock(BigDecimal.valueOf(20));
        material.setReferenceCost(BigDecimal.valueOf(32.50));
        material.setStatus(MaterialStatus.ACTIVE);
        return material;
    }
}

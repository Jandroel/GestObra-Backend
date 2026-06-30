package com.gestobra.suppliers.service;

import com.gestobra.common.exception.ConflictException;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.suppliers.dto.SupplierRequest;
import com.gestobra.suppliers.dto.SupplierStatusUpdateRequest;
import com.gestobra.suppliers.entity.Supplier;
import com.gestobra.suppliers.enums.SupplierStatus;
import com.gestobra.suppliers.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    SupplierRepository supplierRepository;

    @Mock
    PurchaseRepository purchaseRepository;

    @InjectMocks
    SupplierService supplierService;

    @Test
    void shouldCreateValidSupplier() {
        when(supplierRepository.existsByDocumentNumberIgnoreCase("SUP-001")).thenReturn(false);
        when(supplierRepository.save(any())).thenAnswer(invocation -> {
            Supplier supplier = invocation.getArgument(0);
            supplier.setId(UUID.randomUUID());
            return supplier;
        });
        when(purchaseRepository.findTopBySupplierIdOrderByPurchaseDateDesc(any())).thenReturn(Optional.empty());
        when(purchaseRepository.countBySupplierId(any())).thenReturn(0L);

        var response = supplierService.create(request("SUP-001"));

        assertThat(response.name()).isEqualTo("Ferreteria Demo");
        assertThat(response.status()).isEqualTo(SupplierStatus.ACTIVE);
        verify(supplierRepository).save(any(Supplier.class));
    }

    @Test
    void shouldBlockDuplicatedDocument() {
        when(supplierRepository.existsByDocumentNumberIgnoreCase("SUP-001")).thenReturn(true);

        assertThatThrownBy(() -> supplierService.create(request("SUP-001")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Supplier document number is already registered");
    }

    @Test
    void shouldChangeStatus() {
        UUID id = UUID.randomUUID();
        Supplier supplier = supplier(id);
        when(supplierRepository.findById(id)).thenReturn(Optional.of(supplier));
        when(supplierRepository.save(supplier)).thenReturn(supplier);
        when(purchaseRepository.findTopBySupplierIdOrderByPurchaseDateDesc(id)).thenReturn(Optional.empty());
        when(purchaseRepository.countBySupplierId(id)).thenReturn(0L);

        var response = supplierService.updateStatus(id, new SupplierStatusUpdateRequest(SupplierStatus.INACTIVE));

        assertThat(response.status()).isEqualTo(SupplierStatus.INACTIVE);
    }

    private SupplierRequest request(String documentNumber) {
        return new SupplierRequest(
                "Ferreteria Demo",
                documentNumber,
                "supplier@demo.demo",
                "+51 900 000 000",
                "Demo address",
                "Demo contact",
                SupplierStatus.ACTIVE
        );
    }

    private Supplier supplier(UUID id) {
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setName("Ferreteria Demo");
        supplier.setDocumentNumber("SUP-001");
        supplier.setStatus(SupplierStatus.ACTIVE);
        return supplier;
    }
}

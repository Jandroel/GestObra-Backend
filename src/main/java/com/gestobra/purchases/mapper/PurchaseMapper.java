package com.gestobra.purchases.mapper;

import com.gestobra.common.mapper.UserBriefMapper;
import com.gestobra.materials.mapper.MaterialMapper;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;
import com.gestobra.purchases.dto.PurchaseItemResponse;
import com.gestobra.purchases.dto.PurchaseResponse;
import com.gestobra.purchases.dto.PurchaseSummaryResponse;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.entity.PurchaseItem;
import com.gestobra.suppliers.mapper.SupplierMapper;

public final class PurchaseMapper {

    private PurchaseMapper() {
    }

    public static PurchaseSummaryResponse toSummary(Purchase purchase) {
        if (purchase == null) {
            return null;
        }
        return new PurchaseSummaryResponse(
                purchase.getId(),
                purchase.getPurchaseNumber(),
                purchase.getPurchaseDate(),
                purchase.getStatus(),
                purchase.getTotal()
        );
    }

    public static PurchaseResponse toResponse(Purchase purchase) {
        return new PurchaseResponse(
                purchase.getId(),
                SupplierMapper.toSummary(purchase.getSupplier()),
                purchase.getProject() == null ? null : ProjectWorkerMapper.toProjectBrief(purchase.getProject()),
                purchase.getPurchaseNumber(),
                purchase.getPurchaseDate(),
                purchase.getStatus(),
                purchase.getItems().stream().map(PurchaseMapper::toItemResponse).toList(),
                purchase.getSubtotal(),
                purchase.getTax(),
                purchase.getTotal(),
                purchase.getNotes(),
                UserBriefMapper.toBrief(purchase.getCreatedBy()),
                purchase.getCreatedAt(),
                purchase.getUpdatedAt(),
                purchase.getReceivedAt(),
                UserBriefMapper.toBrief(purchase.getReceivedBy())
        );
    }

    public static PurchaseItemResponse toItemResponse(PurchaseItem item) {
        return new PurchaseItemResponse(
                item.getId(),
                MaterialMapper.toSummary(item.getMaterial()),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitCost(),
                item.getTotal()
        );
    }
}

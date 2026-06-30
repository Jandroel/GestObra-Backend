package com.gestobra.inventory.mapper;

import com.gestobra.common.mapper.UserBriefMapper;
import com.gestobra.inventory.dto.InventoryMovementResponse;
import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.materials.mapper.MaterialMapper;
import com.gestobra.projectworkers.mapper.ProjectWorkerMapper;
import com.gestobra.purchases.mapper.PurchaseMapper;

public final class InventoryMovementMapper {

    private InventoryMovementMapper() {
    }

    public static InventoryMovementResponse toResponse(InventoryMovement movement) {
        return new InventoryMovementResponse(
                movement.getId(),
                MaterialMapper.toSummary(movement.getMaterial()),
                movement.getProject() == null ? null : ProjectWorkerMapper.toProjectBrief(movement.getProject()),
                PurchaseMapper.toSummary(movement.getPurchase()),
                movement.getType(),
                movement.getQuantity(),
                movement.getUnitCost(),
                movement.getTotalCost(),
                movement.getReason(),
                movement.getMovementDate(),
                UserBriefMapper.toBrief(movement.getCreatedBy()),
                movement.getStockBefore(),
                movement.getStockAfter(),
                movement.getCreatedAt()
        );
    }
}

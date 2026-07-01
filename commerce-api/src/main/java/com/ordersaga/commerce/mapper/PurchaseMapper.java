package com.ordersaga.commerce.mapper;

import com.ordersaga.commerce.dto.PurchaseLineResponse;
import com.ordersaga.commerce.dto.PurchaseResponse;
import com.ordersaga.commerce.entity.PurchaseEntity;
import com.ordersaga.commerce.entity.PurchaseLineEntity;
import java.util.List;

public final class PurchaseMapper {

    private PurchaseMapper() {
    }

    public static PurchaseResponse toResponse(PurchaseEntity entity) {
        List<PurchaseLineResponse> lines = entity.getItems().stream()
                .map(PurchaseMapper::toLineResponse)
                .toList();
        return new PurchaseResponse(
                entity.getId(),
                entity.getCustomerId(),
                entity.getStatus(),
                entity.getCurrentStep(),
                entity.getTotalAmount(),
                entity.getFailureReason(),
                entity.getCreatedAt(),
                lines);
    }

    private static PurchaseLineResponse toLineResponse(PurchaseLineEntity line) {
        return new PurchaseLineResponse(line.getProductId(), line.getQuantity(), line.getUnitPrice());
    }
}

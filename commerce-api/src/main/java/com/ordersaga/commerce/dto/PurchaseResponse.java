package com.ordersaga.commerce.dto;

import com.ordersaga.contracts.PurchaseStatus;
import com.ordersaga.contracts.SagaStep;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PurchaseResponse(
        UUID id,
        UUID customerId,
        PurchaseStatus status,
        SagaStep currentStep,
        BigDecimal totalAmount,
        String failureReason,
        Instant createdAt,
        List<PurchaseLineResponse> items) {
}

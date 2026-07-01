package com.ordersaga.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentCapturedEvent(
        UUID eventId,
        UUID purchaseId,
        UUID customerId,
        BigDecimal amount,
        Instant occurredAt
) {
}

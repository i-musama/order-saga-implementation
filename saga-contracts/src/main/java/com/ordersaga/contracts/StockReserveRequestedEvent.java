package com.ordersaga.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StockReserveRequestedEvent(
        UUID eventId,
        UUID purchaseId,
        UUID customerId,
        List<LineItemPayload> items,
        Instant occurredAt
) {
}

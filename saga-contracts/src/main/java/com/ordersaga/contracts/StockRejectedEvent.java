package com.ordersaga.contracts;

import java.time.Instant;
import java.util.UUID;

public record StockRejectedEvent(UUID eventId, UUID purchaseId, UUID customerId, String reason, Instant occurredAt) {
}

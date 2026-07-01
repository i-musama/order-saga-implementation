package com.ordersaga.contracts;

import java.time.Instant;
import java.util.UUID;

public record StockReservedEvent(UUID eventId, UUID purchaseId, UUID customerId, Instant occurredAt) {
}

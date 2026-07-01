package com.ordersaga.contracts;

import java.time.Instant;
import java.util.UUID;

public record PurchaseConfirmedEvent(UUID eventId, UUID purchaseId, UUID customerId, Instant occurredAt) {
}

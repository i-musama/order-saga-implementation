package com.ordersaga.contracts;

import java.math.BigDecimal;
import java.util.UUID;

public record LineItemPayload(UUID productId, int quantity, BigDecimal unitPrice) {
}

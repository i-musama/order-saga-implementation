package com.ordersaga.commerce.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseLineResponse(UUID productId, int quantity, BigDecimal unitPrice) {
}

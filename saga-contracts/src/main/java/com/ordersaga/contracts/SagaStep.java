package com.ordersaga.contracts;

public enum SagaStep {
    INITIATED,
    STOCK_CHECKED,
    STOCK_RESERVED,
    PAYMENT_REQUESTED,
    PAYMENT_CAPTURED,
    COMPLETED,
    FAILED
}

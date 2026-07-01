package com.ordersaga.contracts;

public final class SagaTopics {

    public static final String STOCK_RESERVE_REQUESTED = "stock.reserve.requested";
    public static final String STOCK_RESERVED = "stock.reserved";
    public static final String STOCK_REJECTED = "stock.rejected";
    public static final String PAYMENT_PROCESS_REQUESTED = "payment.process.requested";
    public static final String PAYMENT_CAPTURED = "payment.captured";
    public static final String PAYMENT_DECLINED = "payment.declined";
    public static final String PURCHASE_CONFIRMED = "purchase.confirmed";
    public static final String PURCHASE_FAILED = "purchase.failed";

    private SagaTopics() {
    }
}

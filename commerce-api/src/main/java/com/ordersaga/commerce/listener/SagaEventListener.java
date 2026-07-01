package com.ordersaga.commerce.listener;

import com.ordersaga.commerce.saga.SagaOrchestrator;
import com.ordersaga.contracts.PaymentCapturedEvent;
import com.ordersaga.contracts.PaymentDeclinedEvent;
import com.ordersaga.contracts.SagaTopics;
import com.ordersaga.contracts.StockRejectedEvent;
import com.ordersaga.contracts.StockReservedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SagaEventListener {

    private final SagaOrchestrator sagaOrchestrator;

    public SagaEventListener(SagaOrchestrator sagaOrchestrator) {
        this.sagaOrchestrator = sagaOrchestrator;
    }

    @KafkaListener(topics = SagaTopics.STOCK_RESERVED, groupId = "commerce-group")
    public void onStockReserved(StockReservedEvent event) {
        sagaOrchestrator.onStockReserved(event);
    }

    @KafkaListener(topics = SagaTopics.STOCK_REJECTED, groupId = "commerce-group")
    public void onStockRejected(StockRejectedEvent event) {
        sagaOrchestrator.onStockRejected(event);
    }

    @KafkaListener(topics = SagaTopics.PAYMENT_CAPTURED, groupId = "commerce-group")
    public void onPaymentCaptured(PaymentCapturedEvent event) {
        sagaOrchestrator.onPaymentCaptured(event);
    }

    @KafkaListener(topics = SagaTopics.PAYMENT_DECLINED, groupId = "commerce-group")
    public void onPaymentDeclined(PaymentDeclinedEvent event) {
        sagaOrchestrator.onPaymentDeclined(event);
    }
}

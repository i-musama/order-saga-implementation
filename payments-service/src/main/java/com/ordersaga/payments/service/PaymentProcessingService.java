package com.ordersaga.payments.service;

import com.ordersaga.contracts.PaymentCapturedEvent;
import com.ordersaga.contracts.PaymentDeclinedEvent;
import com.ordersaga.contracts.PaymentProcessRequestedEvent;
import com.ordersaga.contracts.SagaTopics;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);

    private final PaymentGatewayClient paymentGatewayClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentProcessingService(
            PaymentGatewayClient paymentGatewayClient, KafkaTemplate<String, Object> kafkaTemplate) {
        this.paymentGatewayClient = paymentGatewayClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void processPayment(PaymentProcessRequestedEvent event) {
        try {
            if (paymentGatewayClient.charge(event.customerId(), event.amount())) {
                PaymentCapturedEvent captured = new PaymentCapturedEvent(
                        UUID.randomUUID(),
                        event.purchaseId(),
                        event.customerId(),
                        event.amount(),
                        Instant.now());
                kafkaTemplate.send(SagaTopics.PAYMENT_CAPTURED, event.purchaseId().toString(), captured);
                log.info("Payment captured for purchase {}", event.purchaseId());
                return;
            }
            decline(event, "Payment gateway returned false");
        } catch (RuntimeException ex) {
            decline(event, ex.getMessage());
        }
    }

    private void decline(PaymentProcessRequestedEvent event, String reason) {
        PaymentDeclinedEvent declined = new PaymentDeclinedEvent(
                UUID.randomUUID(), event.purchaseId(), event.customerId(), reason, Instant.now());
        kafkaTemplate.send(SagaTopics.PAYMENT_DECLINED, event.purchaseId().toString(), declined);
        log.warn("Payment declined for purchase {}: {}", event.purchaseId(), reason);
    }
}

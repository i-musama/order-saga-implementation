package com.ordersaga.payments.listener;

import com.ordersaga.contracts.PaymentProcessRequestedEvent;
import com.ordersaga.contracts.SagaTopics;
import com.ordersaga.payments.service.PaymentProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentProcessListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessListener.class);

    private final PaymentProcessingService paymentProcessingService;

    public PaymentProcessListener(PaymentProcessingService paymentProcessingService) {
        this.paymentProcessingService = paymentProcessingService;
    }

    @KafkaListener(topics = SagaTopics.PAYMENT_PROCESS_REQUESTED, groupId = "payments-group")
    public void onPaymentRequested(PaymentProcessRequestedEvent event) {
        log.info("Processing payment for purchase {}", event.purchaseId());
        paymentProcessingService.processPayment(event);
    }
}

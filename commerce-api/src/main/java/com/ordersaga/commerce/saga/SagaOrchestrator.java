package com.ordersaga.commerce.saga;

import com.ordersaga.commerce.entity.PurchaseEntity;
import com.ordersaga.commerce.repository.PurchaseRepository;
import com.ordersaga.contracts.LineItemPayload;
import com.ordersaga.contracts.PaymentCapturedEvent;
import com.ordersaga.contracts.PaymentDeclinedEvent;
import com.ordersaga.contracts.PaymentProcessRequestedEvent;
import com.ordersaga.contracts.PurchaseConfirmedEvent;
import com.ordersaga.contracts.PurchaseFailedEvent;
import com.ordersaga.contracts.PurchaseStatus;
import com.ordersaga.contracts.SagaStep;
import com.ordersaga.contracts.SagaTopics;
import com.ordersaga.contracts.StockRejectedEvent;
import com.ordersaga.contracts.StockReserveRequestedEvent;
import com.ordersaga.contracts.StockReservedEvent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SagaOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(SagaOrchestrator.class);

    private final PurchaseRepository purchaseRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public SagaOrchestrator(PurchaseRepository purchaseRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.purchaseRepository = purchaseRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void startStockReservation(PurchaseEntity purchase) {
        List<LineItemPayload> items = purchase.getItems().stream()
                .map(line -> new LineItemPayload(line.getProductId(), line.getQuantity(), line.getUnitPrice()))
                .toList();
        StockReserveRequestedEvent event = new StockReserveRequestedEvent(
                UUID.randomUUID(), purchase.getId(), purchase.getCustomerId(), items, Instant.now());
        purchase.setCurrentStep(SagaStep.STOCK_CHECKED);
        purchaseRepository.save(purchase);
        kafkaTemplate.send(SagaTopics.STOCK_RESERVE_REQUESTED, purchase.getId().toString(), event);
        log.info("SAGA {} started stock reservation", purchase.getId());
    }

    @Transactional
    public void onStockReserved(StockReservedEvent event) {
        PurchaseEntity purchase = loadPurchase(event.purchaseId());
        if (purchase.getStatus() != PurchaseStatus.PENDING) {
            return;
        }
        purchase.setStatus(PurchaseStatus.STOCK_RESERVED);
        purchase.setCurrentStep(SagaStep.STOCK_RESERVED);
        purchaseRepository.save(purchase);

        PaymentProcessRequestedEvent paymentEvent = new PaymentProcessRequestedEvent(
                UUID.randomUUID(),
                purchase.getId(),
                purchase.getCustomerId(),
                purchase.getTotalAmount(),
                Instant.now());
        purchase.setCurrentStep(SagaStep.PAYMENT_REQUESTED);
        purchaseRepository.save(purchase);
        kafkaTemplate.send(SagaTopics.PAYMENT_PROCESS_REQUESTED, purchase.getId().toString(), paymentEvent);
        log.info("SAGA {} requested payment", purchase.getId());
    }

    @Transactional
    public void onStockRejected(StockRejectedEvent event) {
        failPurchase(event.purchaseId(), event.reason());
    }

    @Transactional
    public void onPaymentCaptured(PaymentCapturedEvent event) {
        PurchaseEntity purchase = loadPurchase(event.purchaseId());
        if (purchase.getStatus() != PurchaseStatus.STOCK_RESERVED) {
            return;
        }
        purchase.setStatus(PurchaseStatus.CONFIRMED);
        purchase.setCurrentStep(SagaStep.COMPLETED);
        purchaseRepository.save(purchase);

        PurchaseConfirmedEvent confirmed = new PurchaseConfirmedEvent(
                UUID.randomUUID(), purchase.getId(), purchase.getCustomerId(), Instant.now());
        kafkaTemplate.send(SagaTopics.PURCHASE_CONFIRMED, purchase.getId().toString(), confirmed);
        log.info("SAGA {} completed", purchase.getId());
        log.info("AUDIT purchase confirmed id={} customer={}", purchase.getId(), purchase.getCustomerId());
    }

    @Transactional
    public void onPaymentDeclined(PaymentDeclinedEvent event) {
        failPurchase(event.purchaseId(), event.reason());
    }

    private void failPurchase(UUID purchaseId, String reason) {
        PurchaseEntity purchase = loadPurchase(purchaseId);
        if (purchase.getStatus() == PurchaseStatus.CONFIRMED || purchase.getStatus() == PurchaseStatus.FAILED) {
            return;
        }
        purchase.setStatus(PurchaseStatus.FAILED);
        purchase.setCurrentStep(SagaStep.FAILED);
        purchase.setFailureReason(reason);
        purchaseRepository.save(purchase);

        PurchaseFailedEvent failed = new PurchaseFailedEvent(
                UUID.randomUUID(), purchase.getId(), purchase.getCustomerId(), reason, Instant.now());
        kafkaTemplate.send(SagaTopics.PURCHASE_FAILED, purchase.getId().toString(), failed);
        log.warn("SAGA {} failed: {}", purchase.getId(), reason);
        log.info("AUDIT purchase failed id={} reason={}", purchase.getId(), reason);
    }

    private PurchaseEntity loadPurchase(UUID purchaseId) {
        return purchaseRepository
                .findById(purchaseId)
                .orElseThrow(() -> new IllegalStateException("Purchase not found: " + purchaseId));
    }
}

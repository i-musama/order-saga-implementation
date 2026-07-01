package com.ordersaga.warehouse.service;

import com.ordersaga.contracts.LineItemPayload;
import com.ordersaga.contracts.StockReserveRequestedEvent;
import com.ordersaga.contracts.StockReservedEvent;
import com.ordersaga.contracts.StockRejectedEvent;
import com.ordersaga.contracts.SagaTopics;
import com.ordersaga.warehouse.entity.StockLevelEntity;
import com.ordersaga.warehouse.repository.StockLevelRepository;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockReservationService {

    private static final Logger log = LoggerFactory.getLogger(StockReservationService.class);

    private final StockLevelRepository stockLevelRepository;
    private final WarehouseGatewayClient warehouseGatewayClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public StockReservationService(
            StockLevelRepository stockLevelRepository,
            WarehouseGatewayClient warehouseGatewayClient,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.stockLevelRepository = stockLevelRepository;
        this.warehouseGatewayClient = warehouseGatewayClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public void reserveStock(StockReserveRequestedEvent event) {
        try {
            for (LineItemPayload item : event.items()) {
                if (!warehouseGatewayClient.verifyExternalAvailability(item.productId(), item.quantity())) {
                    reject(event, "External warehouse rejected product " + item.productId());
                    return;
                }
                StockLevelEntity stock = stockLevelRepository
                        .findByProductId(item.productId())
                        .orElseThrow(() -> new IllegalStateException("Unknown product " + item.productId()));
                if (stock.getAvailableQuantity() < item.quantity()) {
                    reject(event, "Insufficient stock for product " + item.productId());
                    return;
                }
                stock.setAvailableQuantity(stock.getAvailableQuantity() - item.quantity());
                stockLevelRepository.save(stock);
            }
            StockReservedEvent reserved = new StockReservedEvent(
                    UUID.randomUUID(), event.purchaseId(), event.customerId(), Instant.now());
            kafkaTemplate.send(SagaTopics.STOCK_RESERVED, event.purchaseId().toString(), reserved);
            log.info("Stock reserved for purchase {}", event.purchaseId());
        } catch (RuntimeException ex) {
            reject(event, ex.getMessage());
        }
    }

    public boolean isAvailable(UUID productId, int quantity) {
        return stockLevelRepository
                .findByProductId(productId)
                .map(stock -> stock.getAvailableQuantity() >= quantity)
                .orElse(false);
    }

    private void reject(StockReserveRequestedEvent event, String reason) {
        StockRejectedEvent rejected = new StockRejectedEvent(
                UUID.randomUUID(), event.purchaseId(), event.customerId(), reason, Instant.now());
        kafkaTemplate.send(SagaTopics.STOCK_REJECTED, event.purchaseId().toString(), rejected);
        log.warn("Stock rejected for purchase {}: {}", event.purchaseId(), reason);
    }
}

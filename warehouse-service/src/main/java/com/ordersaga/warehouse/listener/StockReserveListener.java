package com.ordersaga.warehouse.listener;

import com.ordersaga.contracts.SagaTopics;
import com.ordersaga.contracts.StockReserveRequestedEvent;
import com.ordersaga.warehouse.service.StockReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockReserveListener {

    private static final Logger log = LoggerFactory.getLogger(StockReserveListener.class);

    private final StockReservationService stockReservationService;

    public StockReserveListener(StockReservationService stockReservationService) {
        this.stockReservationService = stockReservationService;
    }

    @KafkaListener(topics = SagaTopics.STOCK_RESERVE_REQUESTED, groupId = "warehouse-group")
    public void onStockReserveRequested(StockReserveRequestedEvent event) {
        log.info("Received stock reserve request for purchase {}", event.purchaseId());
        stockReservationService.reserveStock(event);
    }
}

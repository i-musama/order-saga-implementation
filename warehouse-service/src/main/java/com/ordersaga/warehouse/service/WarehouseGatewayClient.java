package com.ordersaga.warehouse.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class WarehouseGatewayClient {

    @CircuitBreaker(name = "warehouseGateway", fallbackMethod = "fallback")
    @Retry(name = "warehouseGateway")
    public boolean verifyExternalAvailability(UUID productId, int quantity) {
        if (productId.toString().startsWith("0000")) {
            throw new IllegalStateException("External warehouse unavailable for product " + productId);
        }
        return quantity > 0;
    }

    private boolean fallback(UUID productId, int quantity, Throwable throwable) {
        return false;
    }
}

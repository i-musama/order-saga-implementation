package com.ordersaga.payments.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentGatewayClient {

    @CircuitBreaker(name = "paymentGateway", fallbackMethod = "fallback")
    @Retry(name = "paymentGateway")
    public boolean charge(UUID customerId, BigDecimal amount) {
        if (BigDecimal.valueOf(999).compareTo(amount) == 0) {
            throw new IllegalStateException("Payment gateway declined amount " + amount);
        }
        return amount.signum() > 0;
    }

    private boolean fallback(UUID customerId, BigDecimal amount, Throwable throwable) {
        return false;
    }
}

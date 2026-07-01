package com.ordersaga.warehouse.web;

import com.ordersaga.warehouse.service.StockReservationService;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/stock")
public class StockAvailabilityController {

    private final StockReservationService stockReservationService;

    public StockAvailabilityController(StockReservationService stockReservationService) {
        this.stockReservationService = stockReservationService;
    }

    @GetMapping("/{productId}/available")
    public Map<String, Object> checkAvailability(
            @PathVariable("productId") UUID productId, @RequestParam("quantity") int quantity) {
        boolean available = stockReservationService.isAvailable(productId, quantity);
        return Map.of("productId", productId, "quantity", quantity, "available", available);
    }
}

package com.ordersaga.commerce.client;

import java.util.Map;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "warehouseClient", url = "${services.warehouse.url}")
public interface WarehouseClient {

    @GetMapping("/internal/stock/{productId}/available")
    Map<String, Object> checkAvailability(
            @PathVariable("productId") UUID productId, @RequestParam("quantity") int quantity);
}

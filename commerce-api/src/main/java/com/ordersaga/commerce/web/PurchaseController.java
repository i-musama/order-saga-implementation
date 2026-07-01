package com.ordersaga.commerce.web;

import com.ordersaga.commerce.dto.CreatePurchaseRequest;
import com.ordersaga.commerce.dto.PurchaseResponse;
import com.ordersaga.commerce.service.PurchaseService;
import com.ordersaga.contracts.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<PurchaseResponse> createPurchase(@Valid @RequestBody CreatePurchaseRequest request) {
        return ApiResponse.ok("Purchase accepted for processing", purchaseService.createPurchase(request));
    }

    @GetMapping("/{purchaseId}")
    public ApiResponse<PurchaseResponse> getPurchase(@PathVariable UUID purchaseId) {
        return ApiResponse.ok(purchaseService.getPurchase(purchaseId));
    }

    @GetMapping("/customers/{customerId}")
    public ApiResponse<List<PurchaseResponse>> getCustomerPurchases(@PathVariable UUID customerId) {
        return ApiResponse.ok(purchaseService.getPurchasesByCustomer(customerId));
    }
}

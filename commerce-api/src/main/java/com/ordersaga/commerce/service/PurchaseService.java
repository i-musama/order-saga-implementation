package com.ordersaga.commerce.service;

import com.ordersaga.commerce.client.WarehouseClient;
import com.ordersaga.commerce.dto.CreatePurchaseLineRequest;
import com.ordersaga.commerce.dto.CreatePurchaseRequest;
import com.ordersaga.commerce.dto.PurchaseResponse;
import com.ordersaga.commerce.entity.PurchaseEntity;
import com.ordersaga.commerce.entity.PurchaseLineEntity;
import com.ordersaga.commerce.mapper.PurchaseMapper;
import com.ordersaga.commerce.repository.PurchaseRepository;
import com.ordersaga.commerce.saga.SagaOrchestrator;
import com.ordersaga.contracts.BusinessException;
import com.ordersaga.contracts.PurchaseStatus;
import com.ordersaga.contracts.ResourceNotFoundException;
import com.ordersaga.contracts.SagaStep;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseService {

    public static final String PURCHASE_CACHE = "purchases";

    private final PurchaseRepository purchaseRepository;
    private final SagaOrchestrator sagaOrchestrator;
    private final WarehouseClient warehouseClient;

    public PurchaseService(
            PurchaseRepository purchaseRepository,
            SagaOrchestrator sagaOrchestrator,
            WarehouseClient warehouseClient) {
        this.purchaseRepository = purchaseRepository;
        this.sagaOrchestrator = sagaOrchestrator;
        this.warehouseClient = warehouseClient;
    }

    @Transactional
    public PurchaseResponse createPurchase(CreatePurchaseRequest request) {
        validateStockAvailability(request.items());

        PurchaseEntity purchase = new PurchaseEntity();
        purchase.setCustomerId(request.customerId());
        purchase.setStatus(PurchaseStatus.PENDING);
        purchase.setCurrentStep(SagaStep.INITIATED);
        purchase.setTotalAmount(calculateTotal(request.items()));

        for (CreatePurchaseLineRequest line : request.items()) {
            PurchaseLineEntity entity = new PurchaseLineEntity();
            entity.setProductId(line.productId());
            entity.setQuantity(line.quantity());
            entity.setUnitPrice(line.unitPrice());
            purchase.addItem(entity);
        }

        PurchaseEntity saved = purchaseRepository.save(purchase);
        sagaOrchestrator.startStockReservation(saved);
        return PurchaseMapper.toResponse(saved);
    }

    @Cacheable(value = PURCHASE_CACHE, key = "#purchaseId")
    public PurchaseResponse getPurchase(UUID purchaseId) {
        PurchaseEntity purchase = purchaseRepository
                .findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found: " + purchaseId));
        return PurchaseMapper.toResponse(purchase);
    }

    public List<PurchaseResponse> getPurchasesByCustomer(UUID customerId) {
        return purchaseRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(PurchaseMapper::toResponse)
                .toList();
    }

    private void validateStockAvailability(List<CreatePurchaseLineRequest> items) {
        for (CreatePurchaseLineRequest item : items) {
            Map<String, Object> response =
                    warehouseClient.checkAvailability(item.productId(), item.quantity());
            Object available = response.get("available");
            if (!(available instanceof Boolean bool) || !bool) {
                throw new BusinessException(
                        "STOCK_UNAVAILABLE",
                        "Insufficient stock for product " + item.productId());
            }
        }
    }

    private BigDecimal calculateTotal(List<CreatePurchaseLineRequest> items) {
        return items.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

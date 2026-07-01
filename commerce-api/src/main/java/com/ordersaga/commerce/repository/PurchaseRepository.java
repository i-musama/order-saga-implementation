package com.ordersaga.commerce.repository;

import com.ordersaga.commerce.entity.PurchaseEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<PurchaseEntity, UUID> {

    List<PurchaseEntity> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
}

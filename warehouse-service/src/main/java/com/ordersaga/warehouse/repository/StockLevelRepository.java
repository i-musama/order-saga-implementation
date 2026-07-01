package com.ordersaga.warehouse.repository;

import com.ordersaga.warehouse.entity.StockLevelEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockLevelRepository extends JpaRepository<StockLevelEntity, UUID> {

    Optional<StockLevelEntity> findByProductId(UUID productId);
}

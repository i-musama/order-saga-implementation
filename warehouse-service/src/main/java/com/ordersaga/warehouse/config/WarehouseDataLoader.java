package com.ordersaga.warehouse.config;

import com.ordersaga.warehouse.entity.StockLevelEntity;
import com.ordersaga.warehouse.repository.StockLevelRepository;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WarehouseDataLoader {

    public static final UUID PRODUCT_ALPHA = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID PRODUCT_BETA = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Bean
    CommandLineRunner seedStock(StockLevelRepository repository) {
        return args -> {
            seedIfMissing(repository, PRODUCT_ALPHA, 100);
            seedIfMissing(repository, PRODUCT_BETA, 50);
        };
    }

    private void seedIfMissing(StockLevelRepository repository, UUID productId, int quantity) {
        if (repository.findByProductId(productId).isEmpty()) {
            StockLevelEntity entity = new StockLevelEntity();
            entity.setProductId(productId);
            entity.setAvailableQuantity(quantity);
            repository.save(entity);
        }
    }
}

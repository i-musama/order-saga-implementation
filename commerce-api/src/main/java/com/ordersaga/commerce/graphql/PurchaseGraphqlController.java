package com.ordersaga.commerce.graphql;

import com.ordersaga.commerce.dto.PurchaseResponse;
import com.ordersaga.commerce.service.PurchaseService;
import java.util.UUID;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class PurchaseGraphqlController {

    private final PurchaseService purchaseService;

    public PurchaseGraphqlController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @QueryMapping
    public PurchaseResponse purchase(@Argument("id") UUID id) {
        return purchaseService.getPurchase(id);
    }
}

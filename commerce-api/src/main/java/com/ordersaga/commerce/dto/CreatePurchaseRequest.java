package com.ordersaga.commerce.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record CreatePurchaseRequest(@NotNull UUID customerId, @NotEmpty @Valid List<CreatePurchaseLineRequest> items) {
}

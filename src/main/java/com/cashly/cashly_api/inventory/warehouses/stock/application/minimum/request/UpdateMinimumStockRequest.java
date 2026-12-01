package com.cashly.cashly_api.inventory.warehouses.stock.application.minimum.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateMinimumStockRequest(
        @NotNull(message = "Minimum stock is required") @DecimalMin(value = "0.0", message = "Minimum stock cannot be negative") BigDecimal minimumStock) {
}

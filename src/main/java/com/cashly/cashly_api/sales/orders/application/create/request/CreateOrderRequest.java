package com.cashly.cashly_api.sales.orders.application.create.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull(message = "Customer is required") UUID customerId,

        @Size(max = 1000, message = "Notes must be at most 1000 characters") String notes,

        @NotEmpty(message = "At least one order line is required") @Valid List<OrderLineRequest> lines,

        List<UUID> quoteIds) {

    public CreateOrderRequest(UUID customerId, String notes,
            List<OrderLineRequest> lines) {
        this(customerId, notes, lines, List.of());
    }

    public record OrderLineRequest(
            @NotNull(message = "Product is required") UUID productId,

            @NotNull(message = "Quantity is required") BigDecimal quantity,

            @NotNull(message = "Unit price is required") BigDecimal unitPrice,

            @Valid List<WarehouseAllocationRequest> warehouseAllocations,

            Boolean sellByLot) {
        public OrderLineRequest(UUID productId, BigDecimal quantity,
                BigDecimal unitPrice,
                List<WarehouseAllocationRequest> warehouseAllocations) {
            this(productId, quantity, unitPrice, warehouseAllocations, false);
        }
    }

    public record WarehouseAllocationRequest(
            @NotNull(message = "Warehouse is required") UUID warehouseId,

            @NotNull(message = "Allocated quantity is required") @DecimalMin(value = "0.0001", message = "Allocated quantity must be greater than zero") BigDecimal allocated) {
    }
}

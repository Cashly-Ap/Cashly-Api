package com.cashly.cashly_api.sales.orders.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderDetailResponse(UUID id, String orderNumber, UUID customerId,
        String customerName, String customerRif, UUID createdBy,
        String createdByName, String status, String notes, BigDecimal subtotal,
        UUID invoiceId, String invoiceNumber, LocalDateTime cancelledAt,
        String cancelledReason, LocalDateTime createdAt,
        LocalDateTime updatedAt, List<OrderLineDetailResponse> lines,
        BigDecimal creditLimit, BigDecimal availableCredit,
        boolean hasLinkedQuotes, boolean hasLinkedInvoices) {

    public OrderDetailResponse(UUID id, String orderNumber, UUID customerId,
            String customerName, String customerRif, UUID createdBy,
            String createdByName, String status, String notes,
            BigDecimal subtotal, UUID invoiceId, String invoiceNumber,
            LocalDateTime cancelledAt, String cancelledReason,
            LocalDateTime createdAt, LocalDateTime updatedAt,
            List<OrderLineDetailResponse> lines, BigDecimal creditLimit,
            BigDecimal availableCredit) {
        this(id, orderNumber, customerId, customerName, customerRif, createdBy,
                createdByName, status, notes, subtotal, invoiceId,
                invoiceNumber, cancelledAt, cancelledReason, createdAt,
                updatedAt, lines, creditLimit, availableCredit, false, false);
    }

    public record OrderLineDetailResponse(UUID id, UUID productId,
            String productName, String productCode, String baseUnit,
            BigDecimal quantity, BigDecimal unitPrice, BigDecimal lineTotal,
            List<AllocationDetail> warehouseAllocations,
            List<WarehouseStockDetail> warehouseStocks, boolean sellByLot,
            String lotType, Integer unitsPerLot, BigDecimal baseQuantity) {
        public OrderLineDetailResponse(UUID id, UUID productId,
                String productName, String productCode, BigDecimal quantity,
                BigDecimal unitPrice, BigDecimal lineTotal,
                List<AllocationDetail> warehouseAllocations,
                List<WarehouseStockDetail> warehouseStocks) {
            this(id, productId, productName, productCode, "UNIT", quantity,
                    unitPrice, lineTotal, warehouseAllocations,
                    warehouseStocks, false, null, null, quantity);
        }

        public record AllocationDetail(UUID warehouseId, String warehouseCode,
                String warehouseName, BigDecimal allocated,
                BigDecimal availableStock) {
        }
    }

    public record WarehouseStockDetail(UUID warehouseId, String warehouseCode,
            String warehouseName, BigDecimal quantity, BigDecimal reserved,
            BigDecimal available) {
    }
}

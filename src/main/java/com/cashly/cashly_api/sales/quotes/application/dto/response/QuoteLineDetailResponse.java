package com.cashly.cashly_api.sales.quotes.application.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record QuoteLineDetailResponse(UUID id, UUID productId,
        String productName, String productCode, String baseUnit,
        BigDecimal quantity, BigDecimal unitPrice, BigDecimal lineTotal,
        List<QuoteAllocationDetailResponse> allocations,
        List<WarehouseStockInfoResponse> warehouseStocks, boolean sellByLot,
        String lotType, Integer unitsPerLot, BigDecimal baseQuantity) {
    public QuoteLineDetailResponse(UUID id, UUID productId, String productName,
            String productCode, BigDecimal quantity, BigDecimal unitPrice,
            BigDecimal lineTotal,
            List<QuoteAllocationDetailResponse> allocations,
            List<WarehouseStockInfoResponse> warehouseStocks) {
        this(id, productId, productName, productCode, "UNIT", quantity,
                unitPrice, lineTotal, allocations, warehouseStocks, false,
                null, null, quantity);
    }
}

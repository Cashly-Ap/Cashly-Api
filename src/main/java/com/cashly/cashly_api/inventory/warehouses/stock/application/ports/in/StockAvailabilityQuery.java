package com.cashly.cashly_api.inventory.warehouses.stock.application.ports.in;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface StockAvailabilityQuery {
    Map<UUID, List<WarehouseStockInfo>> getAllStockByProducts(UUID customerId,
            List<UUID> productIds);
    List<EnrichedStock> enrich(List<AllocationData> allocations);
    List<Availability> getAvailability(
            Collection<AllocationData> allocations);
    record AllocationData(UUID warehouseId, UUID productId,
            BigDecimal allocated) {
    }
    record Availability(UUID warehouseId, UUID productId,
            BigDecimal available) {
    }
    record EnrichedStock(UUID warehouseId, UUID productId, String warehouseCode,
            String warehouseName, BigDecimal availableStock) {
    }
    record WarehouseStockInfo(UUID warehouseId, String warehouseCode,
            String warehouseName, BigDecimal quantity, BigDecimal reserved,
            BigDecimal available) {
    }
}

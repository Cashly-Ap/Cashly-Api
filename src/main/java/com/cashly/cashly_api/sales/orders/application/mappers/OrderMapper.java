package com.cashly.cashly_api.sales.orders.application.mappers;

import com.cashly.cashly_api.sales.orders.application.dto.response.OrderDetailResponse;
import com.cashly.cashly_api.sales.orders.application.dto.response.OrderListResponse;
import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.entity.OrderLine;
import com.cashly.cashly_api.sales.orders.application.ports.out.StockAvailabilityGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderMapper {

    public record WarehouseProductKey(UUID warehouseId, UUID productId) {
    }

    public record WarehouseEnrichment(String code, String name,
            BigDecimal availableStock) {
    }

    private OrderMapper() {
    }

    public static OrderDetailResponse toDetailResponse(Order order,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks,
            Map<WarehouseProductKey, BigDecimal> thisOrderAllocations,
            java.math.BigDecimal creditLimit,
            java.math.BigDecimal availableCredit, boolean hasLinkedQuotes,
            boolean hasLinkedInvoices, Map<UUID, String> baseUnits) {
        List<OrderDetailResponse.OrderLineDetailResponse> lineResponses = order
                .getLines().stream().map(line -> toLineDetailResponse(line,
                        enrichmentMap, productStocks, thisOrderAllocations,
                        baseUnits))
                .toList();

        return new OrderDetailResponse(order.getId().value(),
                order.getOrderNumber().value(), order.getCustomerId(),
                order.getCustomerName(), order.getCustomerRif(),
                order.getCreatedBy(), order.getCreatedByName(),
                order.getStatus().name(), order.getNotes(), order.getSubtotal(),
                order.getInvoiceId(), order.getInvoiceNumber(),
                order.getCancelledAt(), order.getCancelledReason(),
                order.getCreatedAt(), order.getUpdatedAt(), lineResponses,
                creditLimit, availableCredit, hasLinkedQuotes,
                hasLinkedInvoices);
    }

    public static OrderDetailResponse toDetailResponse(Order order,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks) {
        return toDetailResponse(order, enrichmentMap, productStocks, Map.of());
    }

    public static OrderDetailResponse toDetailResponse(Order order,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks,
            Map<WarehouseProductKey, BigDecimal> thisOrderAllocations,
            java.math.BigDecimal creditLimit,
            java.math.BigDecimal availableCredit) {
        return toDetailResponse(order, enrichmentMap, productStocks,
                thisOrderAllocations, creditLimit, availableCredit, false,
                false, Map.of());
    }

    public static OrderDetailResponse toDetailResponse(Order order,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks,
            Map<WarehouseProductKey, BigDecimal> thisOrderAllocations) {
        return toDetailResponse(order, enrichmentMap, productStocks,
                thisOrderAllocations, null, null);
    }

    public static OrderDetailResponse toDetailResponse(Order order) {
        return toDetailResponse(order, Map.of(), Map.of(), Map.of());
    }

    public static OrderListResponse toListResponse(Order order) {
        return new OrderListResponse(order.getId().value(),
                order.getOrderNumber().value(), order.getCustomerId(),
                order.getCustomerName(), order.getStatus().name(),
                order.getSubtotal(), order.getLines().size(),
                order.getInvoiceId(), order.getCreatedAt());
    }

    private static OrderDetailResponse.OrderLineDetailResponse toLineDetailResponse(
            OrderLine line,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks,
            Map<WarehouseProductKey, BigDecimal> thisOrderAllocations,
            Map<UUID, String> baseUnits) {

        List<OrderDetailResponse.OrderLineDetailResponse.AllocationDetail> allocationDetails = line
                .getAllocations().stream().map(a -> {
                    WarehouseProductKey key = new WarehouseProductKey(
                            a.getWarehouseId(), line.getProductId());
                    WarehouseEnrichment enrichment = enrichmentMap.get(key);
                    String code = enrichment != null ? enrichment.code() : null;
                    String name = enrichment != null ? enrichment.name() : null;
                    BigDecimal availableStock = enrichment != null
                            ? enrichment.availableStock()
                            : BigDecimal.ZERO;
                    return new OrderDetailResponse.OrderLineDetailResponse.AllocationDetail(
                            a.getWarehouseId(), code, name, a.getAllocated(),
                            availableStock);
                }).toList();

        List<OrderDetailResponse.WarehouseStockDetail> stockDetails = productStocks
                .getOrDefault(line.getProductId(), List.of()).stream()
                .map(s -> {
                    WarehouseProductKey key = new WarehouseProductKey(
                            s.warehouseId(), line.getProductId());
                    BigDecimal thisAllocation = thisOrderAllocations
                            .getOrDefault(key, BigDecimal.ZERO);
                    return new OrderDetailResponse.WarehouseStockDetail(
                            s.warehouseId(), s.warehouseCode(),
                            s.warehouseName(), s.quantity(),
                            s.reserved().subtract(thisAllocation)
                                    .max(BigDecimal.ZERO),
                            s.available().add(thisAllocation));
                }).toList();

        return new OrderDetailResponse.OrderLineDetailResponse(
                line.getId().value(), line.getProductId(),
                line.getProductName(), line.getProductCode(),
                baseUnits.getOrDefault(line.getProductId(), "UNIT"),
                line.getQuantity(), line.getUnitPrice(), line.getLineTotal(),
                allocationDetails, stockDetails, line.isSellByLot(),
                line.getLotType(), line.getUnitsPerLot(),
                line.getBaseQuantity());
    }
}

package com.cashly.cashly_api.sales.orders.application.get.use_case;

import com.cashly.cashly_api.sales.orders.application.dto.response.OrderDetailResponse;
import com.cashly.cashly_api.sales.orders.application.mappers.OrderMapper;
import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.entity.OrderLine;
import com.cashly.cashly_api.sales.orders.domain.exceptions.OrderNotFoundException;
import com.cashly.cashly_api.sales.orders.domain.repository.OrderRepository;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderId;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderLinkedDocumentsQuery;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderProductCatalogGateway;
import com.cashly.cashly_api.sales.orders.application.ports.out.StockAvailabilityGateway;
import com.cashly.cashly_api.sales.orders.application.ports.out.CustomerCreditGateway;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GetOrderByIdUseCase {

    private final OrderRepository orderRepository;
    private final StockAvailabilityGateway stockEnrichmentService;
    private final CustomerCreditGateway creditGuard;
    private final OrderLinkedDocumentsQuery linkedDocuments;
    private final OrderProductCatalogGateway products;

    public GetOrderByIdUseCase(OrderRepository orderRepository,
            StockAvailabilityGateway stockEnrichmentService,
            CustomerCreditGateway creditGuard,
            OrderLinkedDocumentsQuery linkedDocuments,
            OrderProductCatalogGateway products) {
        this.orderRepository = orderRepository;
        this.stockEnrichmentService = stockEnrichmentService;
        this.creditGuard = creditGuard;
        this.linkedDocuments = linkedDocuments;
        this.products = products;
    }

    public OrderDetailResponse execute(UUID id) {
        Order order = orderRepository.findById(OrderId.of(id))
                .orElseThrow(() -> new OrderNotFoundException(id));

        BigDecimal creditLimit = BigDecimal.ZERO;
        BigDecimal availableCredit = BigDecimal.ZERO;
        try {
            var creditStatus = creditGuard
                    .getCreditLimits(order.getCustomerId());
            creditLimit = creditStatus.creditLimit();
            availableCredit = creditStatus.availableCredit();
        } catch (Exception ignored) {
        }

        List<StockAvailabilityGateway.AllocationData> allocations = order
                .getLines().stream()
                .flatMap(line -> line.getAllocations().stream()
                        .map(a -> new StockAvailabilityGateway.AllocationData(
                                a.getWarehouseId(), line.getProductId(),
                                a.getAllocated())))
                .toList();

        Map<OrderMapper.WarehouseProductKey, BigDecimal> thisOrderAllocations = new HashMap<>();
        for (StockAvailabilityGateway.AllocationData ad : allocations) {
            OrderMapper.WarehouseProductKey key = new OrderMapper.WarehouseProductKey(
                    ad.warehouseId(), ad.productId());
            thisOrderAllocations.merge(key, ad.allocated(), BigDecimal::add);
        }

        List<StockAvailabilityGateway.EnrichedStock> enriched = stockEnrichmentService
                .enrich(allocations);

        Map<OrderMapper.WarehouseProductKey, OrderMapper.WarehouseEnrichment> enrichmentMap = new HashMap<>();
        for (StockAvailabilityGateway.EnrichedStock es : enriched) {
            enrichmentMap.put(
                    new OrderMapper.WarehouseProductKey(es.warehouseId(),
                            es.productId()),
                    new OrderMapper.WarehouseEnrichment(es.warehouseCode(),
                            es.warehouseName(), es.availableStock()));
        }

        List<UUID> productIds = order.getLines().stream()
                .map(OrderLine::getProductId).toList();
        Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks = stockEnrichmentService
                .getAllStockByProducts(order.getCustomerId(), productIds);
        Map<UUID, String> baseUnits = productIds.stream()
                .map(productId -> products.findProduct(productId)
                        .map(product -> Map.entry(productId,
                                product.baseUnit()))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey,
                        Map.Entry::getValue));

        return OrderMapper.toDetailResponse(order, enrichmentMap, productStocks,
                thisOrderAllocations, creditLimit, availableCredit,
                linkedDocuments.hasLinkedQuotes(id),
                linkedDocuments.hasLinkedInvoices(id), baseUnits);
    }
}

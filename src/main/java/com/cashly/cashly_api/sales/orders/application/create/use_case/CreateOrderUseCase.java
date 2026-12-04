package com.cashly.cashly_api.sales.orders.application.create.use_case;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityEvent;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityNotificationRecorder;

import com.cashly.cashly_api.sales.orders.application.ports.out.OrderActorGateway;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderCustomerGateway;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderInventoryGateway;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderProductCatalogGateway;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderQuoteLinkGateway;
import com.cashly.cashly_api.sales.orders.application.create.request.CreateOrderRequest;
import com.cashly.cashly_api.sales.orders.application.dto.response.OrderDetailResponse;
import com.cashly.cashly_api.sales.orders.application.mappers.OrderMapper;
import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.entity.OrderLine;
import com.cashly.cashly_api.sales.orders.domain.entity.OrderLineAllocation;
import com.cashly.cashly_api.sales.orders.domain.repository.OrderRepository;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderNumber;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import com.cashly.cashly_api.platform.audit.application.ports.in.Audited;

public class CreateOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderCustomerGateway customers;
    private final OrderProductCatalogGateway products;
    private final OrderActorGateway actors;
    private final OrderInventoryGateway inventory;
    private final OrderQuoteLinkGateway quoteLinks;

    private final ActivityNotificationRecorder activityNotifications;

    public CreateOrderUseCase(OrderRepository orderRepository,
            OrderCustomerGateway customers, OrderProductCatalogGateway products,
            OrderActorGateway actors, OrderInventoryGateway inventory,
            OrderQuoteLinkGateway quoteLinks,
            ActivityNotificationRecorder activityNotifications) {
        this.activityNotifications = activityNotifications != null
                ? activityNotifications
                : ActivityNotificationRecorder.NONE;
        this.orderRepository = orderRepository;
        this.customers = customers;
        this.products = products;
        this.actors = actors;
        this.inventory = inventory;
        this.quoteLinks = quoteLinks;
    }

    @Transactional
    @Audited(module = "sales", entityType = "ORDER", action = "CREATE")
    public OrderDetailResponse execute(CreateOrderRequest request,
            UUID authenticatedUserId) {
        var customer = customers.findById(request.customerId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found: " + request.customerId()));

        var user = actors.findById(authenticatedUserId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + authenticatedUserId));

        List<OrderLine> lines = buildOrderLines(request);

        int year = LocalDate.now().getYear();
        int sequence = orderRepository.getNextSequenceForYear(year);
        OrderNumber orderNumber = OrderNumber.of(year, sequence);

        Order order = Order.create(orderNumber, customer.id(),
                customer.legalName(), customer.rif(), user.id(), user.name(),
                request.notes(), lines);

        Order saved = orderRepository.save(order);
        quoteLinks.linkQuotes(saved.getId().value(),
                saved.getOrderNumber().value(), customer.id(),
                request.quoteIds());
        activityNotifications.record(ActivityEvent.of("SALES_ORDERS",
                "CREATE", "ORDER", saved.getId().value(),
                saved.getOrderNumber().value(), authenticatedUserId));
        return OrderMapper.toDetailResponse(saved);
    }

    private List<OrderLine> buildOrderLines(CreateOrderRequest request) {
        return request.lines().stream().map(lineRequest -> {
            var product = products.findProduct(lineRequest.productId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product not found: " + lineRequest.productId()));

            boolean sellByLot = Boolean.TRUE.equals(lineRequest.sellByLot());
            BigDecimal factor = lotFactor(sellByLot, product);
            List<OrderLineAllocation> allocations = applyStockAllocations(
                    lineRequest, product.id(), factor);

            return OrderLine.create(product.id(), product.name(),
                    product.code(), product.categoryId(),
                    lineRequest.quantity(), lineRequest.unitPrice(), sellByLot,
                    sellByLot ? product.lotType() : null,
                    sellByLot ? product.unitsPerLot() : null,
                    lineRequest.quantity().multiply(factor), allocations);
        }).toList();
    }

    private BigDecimal lotFactor(boolean sellByLot,
            OrderProductCatalogGateway.ProductReference product) {
        if (!sellByLot) {
            return BigDecimal.ONE;
        }
        if (!product.sellByLot() || product.unitsPerLot() == null) {
            throw new IllegalArgumentException(
                    "Product cannot be sold by lot: " + product.id());
        }
        return BigDecimal.valueOf(product.unitsPerLot());
    }

    private List<OrderLineAllocation> applyStockAllocations(
            CreateOrderRequest.OrderLineRequest lineRequest, UUID productId,
            BigDecimal factor) {
        List<OrderLineAllocation> allocations = new java.util.ArrayList<>();
        for (CreateOrderRequest.WarehouseAllocationRequest allocation : lineRequest
                .warehouseAllocations()) {
            BigDecimal baseAllocated = allocation.allocated().multiply(factor);
            inventory.reserve(List.of(new OrderInventoryGateway.Allocation(
                    allocation.warehouseId(), productId, baseAllocated)));

            allocations.add(OrderLineAllocation.create(allocation.warehouseId(),
                    baseAllocated));
        }
        return allocations;
    }
}

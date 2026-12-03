package com.cashly.cashly_api.sales.orders.application.cancel.use_case;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityEvent;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityNotificationRecorder;

import com.cashly.cashly_api.sales.orders.application.ports.out.OrderInventoryGateway;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderQuoteLinkGateway;
import com.cashly.cashly_api.sales.orders.application.cancel.request.CancelOrderRequest;
import com.cashly.cashly_api.sales.orders.application.dto.response.OrderDetailResponse;
import com.cashly.cashly_api.sales.orders.application.mappers.OrderMapper;
import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.exceptions.OrderNotFoundException;
import com.cashly.cashly_api.sales.orders.domain.repository.OrderRepository;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderId;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderStatus;
import jakarta.transaction.Transactional;

import java.util.UUID;
import com.cashly.cashly_api.platform.audit.application.ports.in.Audited;

public class CancelOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderInventoryGateway inventory;
    private final OrderQuoteLinkGateway quoteLinks;

    private final ActivityNotificationRecorder activityNotifications;

    public CancelOrderUseCase(OrderRepository orderRepository,
            OrderInventoryGateway inventory, OrderQuoteLinkGateway quoteLinks,
            ActivityNotificationRecorder activityNotifications) {
        this.activityNotifications = activityNotifications != null
                ? activityNotifications
                : ActivityNotificationRecorder.NONE;
        this.orderRepository = orderRepository;
        this.inventory = inventory;
        this.quoteLinks = quoteLinks;
    }

    @Transactional
    @Audited(module = "sales", entityType = "ORDER", action = "CANCEL")
    public OrderDetailResponse execute(UUID id, CancelOrderRequest request) {
        Order order = orderRepository.findById(OrderId.of(id))
                .orElseThrow(() -> new OrderNotFoundException(id));

        OrderStatus previousStatus = order.getStatus();
        order.cancel(request.reason());
        revertStockAllocations(order, previousStatus);

        Order saved = orderRepository.save(order);
        quoteLinks.revertQuotes(saved.getId().value());
        activityNotifications.record(ActivityEvent.of("SALES_ORDERS",
                "CANCEL", "ORDER", saved.getId().value(),
                saved.getOrderNumber().value(), null));
        return OrderMapper.toDetailResponse(saved);
    }

    private void revertStockAllocations(Order order,
            OrderStatus previousStatus) {
        boolean wasConfirmedOrInvoiced = previousStatus == OrderStatus.CONFIRMED
                || previousStatus == OrderStatus.INVOICED;

        var allocations = order.getLines().stream().flatMap(line -> line
                .getAllocations().stream()
                .map(allocation -> new OrderInventoryGateway.Allocation(
                        allocation.getWarehouseId(), line.getProductId(),
                        allocation.getAllocated())))
                .toList();
        if (wasConfirmedOrInvoiced) {
            inventory.restore(allocations,
                    new OrderInventoryGateway.Reference(order.getId().value(),
                            order.getOrderNumber().value(), "Order cancelled"));
        } else {
            inventory.release(allocations);
        }
    }
}

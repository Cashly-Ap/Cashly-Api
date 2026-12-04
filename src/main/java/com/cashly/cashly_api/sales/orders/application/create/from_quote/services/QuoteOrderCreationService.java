package com.cashly.cashly_api.sales.orders.application.create.from_quote.services;

import com.cashly.cashly_api.sales.orders.application.ports.in.QuoteOrderCreationApi;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderInventoryGateway;
import com.cashly.cashly_api.sales.orders.domain.entity.Order;
import com.cashly.cashly_api.sales.orders.domain.entity.OrderLine;
import com.cashly.cashly_api.sales.orders.domain.entity.OrderLineAllocation;
import com.cashly.cashly_api.sales.orders.domain.repository.OrderRepository;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderId;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderNumber;
import com.cashly.cashly_api.sales.orders.domain.valueobjects.OrderStatus;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class QuoteOrderCreationService implements QuoteOrderCreationApi {
    private final OrderRepository orders;
    private final OrderInventoryGateway inventory;

    public QuoteOrderCreationService(OrderRepository orders,
            OrderInventoryGateway inventory) {
        this.orders = orders;
        this.inventory = inventory;
    }

    @Override
    @Transactional
    public CreatedOrder create(Command command) {
        int year = LocalDate.now().getYear();
        var number = OrderNumber.of(year, orders.getNextSequenceForYear(year));
        var lines = command.lines().stream().map(line -> {
            var factor = line.sellByLot() && line.unitsPerLot() != null
                    ? java.math.BigDecimal.valueOf(line.unitsPerLot())
                    : java.math.BigDecimal.ONE;
            var allocations = line.allocations().stream()
                    .map(item -> OrderLineAllocation.create(item.warehouseId(),
                            item.quantity().multiply(factor)))
                    .toList();
            return OrderLine.create(line.productId(), line.productName(),
                    line.productCode(), line.categoryId(), line.quantity(),
                    line.unitPrice(), line.sellByLot(), line.lotType(),
                    line.unitsPerLot(), line.baseQuantity(), allocations);
        }).toList();
        var order = Order.reconstitute(OrderId.generate(), number,
                command.customerId(), command.customerName(),
                command.customerRif(), command.actorId(), command.actorName(),
                OrderStatus.CONFIRMED, null, null, null, null, null, lines,
                LocalDateTime.now(), LocalDateTime.now());
        inventory.deduct(command.lines().stream().flatMap(line -> {
            var factor = line.sellByLot() && line.unitsPerLot() != null
                    ? java.math.BigDecimal.valueOf(line.unitsPerLot())
                    : java.math.BigDecimal.ONE;
            return line.allocations().stream()
                    .map(item -> new OrderInventoryGateway.Allocation(
                            item.warehouseId(), item.productId(),
                            item.quantity().multiply(factor)));
        }).toList());
        var saved = orders.save(order);
        return new CreatedOrder(saved.getId().value(),
                saved.getOrderNumber().value());
    }
}

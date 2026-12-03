package com.cashly.cashly_api.sales.orders.application.ports.out;

import java.util.List;
import java.util.UUID;

public interface OrderQuoteLinkGateway {

    void linkQuotes(UUID orderId, String orderNumber, UUID customerId,
            List<UUID> quoteIds);

    void replaceQuotes(UUID orderId, String orderNumber, UUID customerId,
            List<UUID> quoteIds);

    void revertQuotes(UUID orderId);
}

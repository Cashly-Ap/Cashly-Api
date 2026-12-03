package com.cashly.cashly_api.sales.orders.application.ports.out;

import com.cashly.cashly_api.sales.orders.application.dto.response.LinkedDocumentResponse;
import com.cashly.cashly_api.shared.dto.PageResponse;

import java.util.UUID;

public interface OrderLinkedDocumentsQuery {

    PageResponse<LinkedDocumentResponse> findLinkedQuotes(UUID orderId,
            int page, int size, String sort);

    PageResponse<LinkedDocumentResponse> findLinkedInvoices(UUID orderId,
            int page, int size, String sort);

    boolean hasLinkedQuotes(UUID orderId);

    boolean hasLinkedInvoices(UUID orderId);
}

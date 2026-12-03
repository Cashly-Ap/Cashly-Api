package com.cashly.cashly_api.sales.invoices.invoices.application.ports.out;

import com.cashly.cashly_api.sales.invoices.invoices.application.dto.response.InvoiceLinkedDocumentResponse;
import com.cashly.cashly_api.shared.dto.PageResponse;

import java.util.UUID;

public interface InvoiceLinkedDocumentsQuery {

    PageResponse<InvoiceLinkedDocumentResponse> findLinkedOrders(UUID invoiceId,
            int page, int size, String sort);

    PageResponse<InvoiceLinkedDocumentResponse> findLinkedQuotes(UUID invoiceId,
            int page, int size, String sort);
}

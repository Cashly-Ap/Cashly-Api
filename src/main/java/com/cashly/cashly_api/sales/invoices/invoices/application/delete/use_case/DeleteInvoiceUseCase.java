package com.cashly.cashly_api.sales.invoices.invoices.application.delete.use_case;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityEvent;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityNotificationRecorder;

import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.Invoice;
import com.cashly.cashly_api.sales.invoices.invoices.domain.exceptions.InvoiceNotFoundException;
import com.cashly.cashly_api.sales.invoices.invoices.domain.repository.InvoiceRepository;
import com.cashly.cashly_api.sales.invoices.invoices.domain.valueobjects.InvoiceId;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceOrderGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceQuoteGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InventoryGateway;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.UUID;
import com.cashly.cashly_api.platform.audit.application.ports.in.Audited;

@Service
public class DeleteInvoiceUseCase {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceOrderGateway orders;
    private final InvoiceQuoteGateway quotes;
    private final InventoryGateway inventoryGateway;

    private final ActivityNotificationRecorder activityNotifications;

    public DeleteInvoiceUseCase(InvoiceRepository invoiceRepository,
            InvoiceOrderGateway orders, InvoiceQuoteGateway quotes,
            InventoryGateway inventoryGateway,
            ActivityNotificationRecorder activityNotifications) {
        this.activityNotifications = activityNotifications != null
                ? activityNotifications
                : ActivityNotificationRecorder.NONE;
        this.invoiceRepository = invoiceRepository;
        this.orders = orders;
        this.quotes = quotes;
        this.inventoryGateway = inventoryGateway;
    }

    @Transactional
    @Audited(module = "sales", entityType = "INVOICE", action = "DELETE")
    public void execute(UUID id) {
        Invoice invoice = invoiceRepository.findById(InvoiceId.of(id))
                .orElseThrow(() -> new InvoiceNotFoundException(id));

        invoice.delete();
        revertLinkedDocuments(invoice);
        revertStockAllocations(invoice);

        activityNotifications.record(ActivityEvent.of("SALES_INVOICES_INVOICES",
                "DELETE", "INVOICE", invoice.getId().value(),
                invoice.getInvoiceNumber().value(), null));
        invoiceRepository.deleteById(InvoiceId.of(id));
    }

    private void revertLinkedDocuments(Invoice invoice) {
        LinkedHashSet<UUID> orderIds = new LinkedHashSet<>(
                invoice.getOrderIds());
        if (invoice.getOrderId() != null) {
            orderIds.add(invoice.getOrderId());
        }
        for (UUID orderId : orderIds) {
            orders.revertInvoiceLink(orderId);
        }
        for (UUID quoteId : invoice.getQuoteIds()) {
            quotes.revertInvoiceLink(quoteId);
        }
    }

    private void revertStockAllocations(Invoice invoice) {
        inventoryGateway.releaseInvoiceReservations(
                InventoryGateway.InvoiceInventoryCommand.from(invoice));
    }
}

package com.cashly.cashly_api.sales.invoices.invoices.application.create.use_case;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityEvent;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityNotificationRecorder;

import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.ActorIdentityGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.CustomerCreditTermsGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InventoryGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceCatalogGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceCustomerGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceOrderGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceQuoteGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.create.request.CreateInvoiceRequest;
import com.cashly.cashly_api.sales.invoices.invoices.application.dto.response.InvoiceDetailResponse;
import com.cashly.cashly_api.sales.invoices.invoices.application.mappers.InvoiceMapper;
import com.cashly.cashly_api.sales.invoices.invoices.application.issue.request.IssueInvoiceCommand;
import com.cashly.cashly_api.sales.invoices.invoices.application.issue.model.InvoiceOrigin;
import com.cashly.cashly_api.sales.invoices.invoices.application.issue.services.IssueInvoiceService;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.Invoice;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.InvoiceLine;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.InvoiceLineAllocation;
import com.cashly.cashly_api.sales.invoices.invoices.domain.repository.InvoiceRepository;
import com.cashly.cashly_api.sales.invoices.invoices.domain.valueobjects.InvoiceNumber;
import com.cashly.cashly_api.sales.invoices.invoices.domain.valueobjects.PaymentType;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import com.cashly.cashly_api.platform.audit.application.ports.in.Audited;

@Service
public class CreateInvoiceUseCase {
    private final InvoiceRepository invoices;
    private final InvoiceOrderGateway orders;
    private final InvoiceCustomerGateway customers;
    private final CustomerCreditTermsGateway customerCreditTerms;
    private final ActorIdentityGateway actors;
    private final InvoiceCatalogGateway catalog;
    private final InventoryGateway inventory;
    private final IssueInvoiceService issuance;
    private final InvoiceQuoteGateway quotes;

    private final ActivityNotificationRecorder activityNotifications;

    public CreateInvoiceUseCase(InvoiceRepository invoices,
            InvoiceOrderGateway orders, InvoiceCustomerGateway customers,
            CustomerCreditTermsGateway customerCreditTerms,
            ActorIdentityGateway actors, InvoiceCatalogGateway catalog,
            InventoryGateway inventory, IssueInvoiceService issuance,
            InvoiceQuoteGateway quotes,
            ActivityNotificationRecorder activityNotifications) {
        this.activityNotifications = activityNotifications != null
                ? activityNotifications
                : ActivityNotificationRecorder.NONE;
        this.invoices = invoices;
        this.orders = orders;
        this.customers = customers;
        this.customerCreditTerms = customerCreditTerms;
        this.actors = actors;
        this.catalog = catalog;
        this.inventory = inventory;
        this.issuance = issuance;
        this.quotes = quotes;
    }

    @Transactional
    @Audited(module = "sales", entityType = "INVOICE", action = "CREATE")
    public InvoiceDetailResponse execute(CreateInvoiceRequest request,
            UUID authenticatedUserId) {
        UUID customerId;
        String customerName;
        String customerRif;
        UUID createdBy;
        String createdByName;
        UUID primaryOrderId = null;
        String primaryOrderNumber = null;
        List<UUID> orderIds = request.orderIds() == null
                ? List.of()
                : request.orderIds();
        List<UUID> quoteIds = request.quoteIds() == null
                ? List.of()
                : request.quoteIds();
        requireUnique(orderIds, "orderIds");
        requireUnique(quoteIds, "quoteIds");
        List<InvoiceLine> lines;

        if (request.orderId() != null) {
            InvoiceOrderGateway.Order order = orders
                    .findOrder(request.orderId());
            if (!"CONFIRMED".equals(order.status())) {
                throw new IllegalStateException(
                        "Only CONFIRMED orders can be invoiced");
            }
            ActorIdentityGateway.Actor actor = actors
                    .requireActor(authenticatedUserId);
            customerId = order.customerId();
            customerName = order.customerName();
            customerRif = order.customerRif();
            createdBy = authenticatedUserId;
            createdByName = actor.name();
            primaryOrderId = order.id();
            primaryOrderNumber = order.number();
            lines = order.lines().stream().map(line -> InvoiceLine.create(
                    line.productId(), line.productName(), line.productCode(),
                    line.quantity(), line.unitPrice(),
                    line.allocations().stream()
                            .map(allocation -> InvoiceLineAllocation.create(
                                    allocation.warehouseId(),
                                    allocation.quantity()))
                            .toList()))
                    .toList();
        } else {
            InvoiceCustomerGateway.Customer customer = customers
                    .findCustomer(request.customerId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Customer not found: " + request.customerId()));
            ActorIdentityGateway.Actor actor = actors
                    .requireActor(authenticatedUserId);
            customerId = customer.id();
            customerName = customer.name();
            customerRif = customer.rif();
            createdBy = authenticatedUserId;
            createdByName = actor.name();
            lines = request.lines().stream().map(line -> {
                InvoiceCatalogGateway.Product product = catalog
                        .findProduct(line.productId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Product not found: " + line.productId()));
                return buildManualLine(line, product);
            }).toList();
        }

        validateSources(orderIds, quoteIds, customerId);
        customers.findCustomer(customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found: " + customerId));
        PaymentType paymentType = PaymentType.valueOf(request.paymentType());
        LocalDate issueDate = request.issueDate() != null
                ? request.issueDate()
                : LocalDate.now();
        LocalDate dueDate = issueDate
                .plusDays(customerCreditTerms.creditDays(customerId));
        int year = LocalDate.now().getYear();
        InvoiceNumber invoiceNumber = InvoiceNumber.of(year,
                invoices.getNextSequenceForYear(year));

        Invoice invoice = Invoice.create(invoiceNumber, customerId,
                customerName, customerRif, createdBy, createdByName,
                primaryOrderId, primaryOrderNumber, orderIds, quoteIds,
                paymentType, request.notes(), lines, issueDate, dueDate);

        Invoice saved;
        if (primaryOrderId != null) {
            saved = issuance.issue(invoice,
                    new IssueInvoiceCommand(request.confirmationPassword(),
                            request.useBalance(), request.balanceAmount(),
                            request.paymentMethodId()),
                    InvoiceOrigin.CONFIRMED_ORDER, authenticatedUserId,
                    issueDate, dueDate);
        } else {
            saved = invoices.save(invoice);
        }
        markSourcesAsConverted(saved, orderIds, quoteIds, primaryOrderId);
        activityNotifications.record(ActivityEvent.of("SALES_INVOICES_INVOICES",
                "CREATE", "INVOICE", saved.getId().value(),
                saved.getInvoiceNumber().value(), authenticatedUserId));
        return InvoiceMapper.toDetailResponse(saved);
    }

    private void markSourcesAsConverted(Invoice invoice, List<UUID> orderIds,
            List<UUID> quoteIds, UUID primaryOrderId) {
        UUID invoiceId = invoice.getId().value();
        String invoiceNumber = invoice.getInvoiceNumber().value();
        LinkedHashSet<UUID> allOrderIds = new LinkedHashSet<>(orderIds);
        if (primaryOrderId != null) {
            allOrderIds.add(primaryOrderId);
        }
        for (UUID orderId : allOrderIds) {
            orders.markAsInvoiced(orderId, invoiceId, invoiceNumber);
        }
        for (UUID quoteId : quoteIds) {
            quotes.markAsConvertedToInvoice(quoteId, invoiceId, invoiceNumber);
        }
    }

    private void requireUnique(List<UUID> ids, String field) {
        if (new LinkedHashSet<>(ids).size() != ids.size()) {
            throw new IllegalArgumentException(
                    "Duplicate ids are not allowed in " + field);
        }
    }

    private void validateSources(List<UUID> orderIds, List<UUID> quoteIds,
            UUID customerId) {
        for (UUID orderId : orderIds) {
            InvoiceOrderGateway.Order order = orders.findOrder(orderId);
            if (!customerId.equals(order.customerId())) {
                throw new IllegalArgumentException(
                        "Order does not belong to the invoice customer: "
                                + orderId);
            }
            if (!order.status().equals("CONFIRMED")) {
                throw new IllegalArgumentException(
                        "Only confirmed orders can be linked to an invoice: "
                                + orderId);
            }
        }
        for (UUID quoteId : quoteIds) {
            InvoiceQuoteGateway.Quote quote = quotes.findQuote(quoteId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Quote not found: " + quoteId));
            if (!customerId.equals(quote.customerId())) {
                throw new IllegalArgumentException(
                        "Quote does not belong to the invoice customer: "
                                + quoteId);
            }
            if (!quote.status().equals("DRAFT")) {
                throw new IllegalArgumentException(
                        "Only draft quotes can be linked to an invoice: "
                                + quoteId);
            }
        }
    }

    private InvoiceLine buildManualLine(
            CreateInvoiceRequest.InvoiceLineRequest lineRequest,
            InvoiceCatalogGateway.Product product) {
        boolean sellByLot = Boolean.TRUE.equals(lineRequest.sellByLot());
        BigDecimal factor = lotFactor(sellByLot, product);
        BigDecimal baseQuantity = lineRequest.quantity().multiply(factor);
        List<InvoiceLineAllocation> allocations = applyStockAllocations(
                lineRequest, product.id(), factor);
        return InvoiceLine.create(product.id(), product.name(),
                product.code(), lineRequest.quantity(), lineRequest.unitPrice(),
                sellByLot, sellByLot ? product.lotType() : null,
                sellByLot ? product.unitsPerLot() : null, baseQuantity,
                allocations);
    }

    private BigDecimal lotFactor(boolean sellByLot,
            InvoiceCatalogGateway.Product product) {
        if (!sellByLot) {
            return BigDecimal.ONE;
        }
        if (!product.sellByLot() || product.unitsPerLot() == null) {
            throw new IllegalArgumentException(
                    "Product cannot be sold by lot: " + product.id());
        }
        return BigDecimal.valueOf(product.unitsPerLot());
    }

    private List<InvoiceLineAllocation> applyStockAllocations(
            CreateInvoiceRequest.InvoiceLineRequest lineRequest, UUID productId,
            BigDecimal factor) {
        inventory.reserveAllocations(lineRequest.warehouseAllocations().stream()
                .map(allocation -> new InventoryGateway.Allocation(
                        allocation.warehouseId(), productId,
                        allocation.allocated().multiply(factor)))
                .toList());
        return lineRequest.warehouseAllocations().stream()
                .map(allocation -> InvoiceLineAllocation.create(
                        allocation.warehouseId(),
                        allocation.allocated().multiply(factor)))
                .toList();
    }
}

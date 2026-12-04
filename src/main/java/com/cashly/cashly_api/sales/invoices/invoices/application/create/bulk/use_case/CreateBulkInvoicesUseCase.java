package com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.use_case;

import com.cashly.cashly_api.platform.audit.application.ports.in.AuditRecorder;
import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityEvent;
import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityNotificationRecorder;
import com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.exceptions.BulkInvoiceValidationException;
import com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.exceptions.BulkInvoiceValidationException.BulkInvoiceError;
import com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.request.CreateBulkInvoicesRequest;
import com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.response.BulkInvoiceResponse;
import com.cashly.cashly_api.sales.invoices.invoices.application.create.request.CreateInvoiceRequest;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.ActorIdentityGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.BulkInvoiceCustomerGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.BulkInvoiceCustomerGateway.CustomerTerms;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InventoryGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceCatalogGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.InvoiceCatalogGateway.Product;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.StockAvailabilityGateway;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.StockAvailabilityGateway.AllocationData;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.StockAvailabilityGateway.Availability;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.Invoice;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.InvoiceLine;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.InvoiceLineAllocation;
import com.cashly.cashly_api.sales.invoices.invoices.domain.repository.InvoiceRepository;
import com.cashly.cashly_api.sales.invoices.invoices.domain.valueobjects.InvoiceNumber;
import com.cashly.cashly_api.sales.invoices.invoices.domain.valueobjects.PaymentType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CreateBulkInvoicesUseCase {

    private static final String MODULE = "SALES_INVOICES_INVOICES";

    private final InvoiceRepository invoices;
    private final BulkInvoiceCustomerGateway customers;
    private final InvoiceCatalogGateway catalog;
    private final StockAvailabilityGateway stock;
    private final InventoryGateway inventory;
    private final ActorIdentityGateway actors;
    private final ActivityNotificationRecorder activityNotifications;
    private final AuditRecorder auditRecorder;

    public CreateBulkInvoicesUseCase(InvoiceRepository invoices,
            BulkInvoiceCustomerGateway customers,
            InvoiceCatalogGateway catalog, StockAvailabilityGateway stock,
            InventoryGateway inventory, ActorIdentityGateway actors,
            ActivityNotificationRecorder activityNotifications,
            AuditRecorder auditRecorder) {
        this.invoices = invoices;
        this.customers = customers;
        this.catalog = catalog;
        this.stock = stock;
        this.inventory = inventory;
        this.actors = actors;
        this.activityNotifications = activityNotifications != null
                ? activityNotifications
                : ActivityNotificationRecorder.NONE;
        this.auditRecorder = auditRecorder != null
                ? auditRecorder
                : AuditRecorder.NONE;
    }

    @Transactional
    public BulkInvoiceResponse execute(CreateBulkInvoicesRequest request,
            UUID authenticatedUserId) {
        List<UUID> customerIds = request.customerIds();
        requireUnique(customerIds, "customerIds");

        PaymentType paymentType = PaymentType.valueOf(request.paymentType());
        LocalDate issueDate = request.issueDate() != null
                ? request.issueDate()
                : LocalDate.now();

        ActorIdentityGateway.Actor actor = actors
                .requireActor(authenticatedUserId);
        Map<UUID, CustomerTerms> customerTerms = customers
                .findByIds(customerIds);

        List<BulkInvoiceError> errors = new ArrayList<>();
        validateCustomers(customerIds, customerTerms, paymentType, errors);

        Set<UUID> productIds = request.lines().stream()
                .map(CreateInvoiceRequest.InvoiceLineRequest::productId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<UUID, Product> products = catalog.findProducts(productIds);
        validateProducts(productIds, products, errors);

        Map<StockKey, BigDecimal> perInvoiceDemand = aggregateDemand(
                request.lines(), products);
        Map<StockKey, BigDecimal> required = multiply(perInvoiceDemand,
                customerIds.size());
        validateStock(required, customerIds.size(), errors);

        if (!errors.isEmpty()) {
            throw new BulkInvoiceValidationException(errors);
        }

        int year = issueDate.getYear();
        int firstNumber = invoices.reserveNextSequenceBlock(year,
                customerIds.size());
        inventory.reserveAllocations(toAllocations(required));

        List<Invoice> drafts = buildInvoices(customerIds, customerTerms,
                products, request, paymentType, issueDate, year, firstNumber,
                authenticatedUserId, actor.name());
        List<Invoice> saved = invoices.saveAll(drafts);

        recordBatchSideEffects(saved, authenticatedUserId);

        return new BulkInvoiceResponse(saved.stream().map(this::toItem).toList());
    }

    private void validateCustomers(List<UUID> customerIds,
            Map<UUID, CustomerTerms> customerTerms, PaymentType paymentType,
            List<BulkInvoiceError> errors) {
        for (UUID customerId : customerIds) {
            CustomerTerms customer = customerTerms.get(customerId);
            if (customer == null) {
                errors.add(new BulkInvoiceError(customerId, null, null,
                        "CUSTOMER_NOT_FOUND",
                        "El cliente no existe: " + customerId));
                continue;
            }
            if (!customer.active()) {
                errors.add(new BulkInvoiceError(customerId, null, null,
                        "CUSTOMER_INACTIVE",
                        "El cliente está inactivo: " + customer.name()));
                continue;
            }
            if (paymentType == PaymentType.CREDIT
                    && customer.creditLimit().signum() <= 0) {
                errors.add(new BulkInvoiceError(customerId, null, null,
                        "CUSTOMER_WITHOUT_CREDIT",
                        "El cliente no tiene crédito habilitado: "
                                + customer.name()));
            }
        }
    }

    private void validateProducts(Set<UUID> productIds,
            Map<UUID, Product> products, List<BulkInvoiceError> errors) {
        for (UUID productId : productIds) {
            if (!products.containsKey(productId)) {
                errors.add(new BulkInvoiceError(null, productId, null,
                        "PRODUCT_NOT_FOUND",
                        "El producto no existe: " + productId));
            }
        }
    }

    private Map<StockKey, BigDecimal> aggregateDemand(
            List<CreateInvoiceRequest.InvoiceLineRequest> lines,
            Map<UUID, Product> products) {
        Map<StockKey, BigDecimal> demand = new LinkedHashMap<>();
        for (CreateInvoiceRequest.InvoiceLineRequest line : lines) {
            BigDecimal factor = lotFactor(line,
                    products.get(line.productId()));
            for (CreateInvoiceRequest.WarehouseAllocationRequest allocation : line
                    .warehouseAllocations()) {
                StockKey key = new StockKey(allocation.warehouseId(),
                        line.productId());
                demand.merge(key,
                        allocation.allocated().multiply(factor),
                        BigDecimal::add);
            }
        }
        return demand;
    }

    private Map<StockKey, BigDecimal> multiply(
            Map<StockKey, BigDecimal> demand, int copies) {
        Map<StockKey, BigDecimal> required = new LinkedHashMap<>();
        BigDecimal multiplier = BigDecimal.valueOf(copies);
        demand.forEach((key, value) -> required.put(key,
                value.multiply(multiplier)));
        return required;
    }

    private void validateStock(Map<StockKey, BigDecimal> required,
            int invoiceCount, List<BulkInvoiceError> errors) {
        List<AllocationData> allocations = required.entrySet().stream()
                .map(entry -> new AllocationData(entry.getKey().warehouseId(),
                        entry.getKey().productId(), entry.getValue()))
                .toList();
        Map<StockKey, BigDecimal> available = stock
                .getAvailability(allocations).stream()
                .collect(Collectors.toMap(
                        item -> new StockKey(item.warehouseId(),
                                item.productId()),
                        Availability::available));

        required.forEach((key, demanded) -> {
            BigDecimal current = available.getOrDefault(key,
                    BigDecimal.ZERO);
            if (demanded.compareTo(current) > 0) {
                errors.add(new BulkInvoiceError(null, key.productId(),
                        key.warehouseId(), "INSUFFICIENT_STOCK",
                        "Stock insuficiente para " + invoiceCount
                                + " facturas: se requieren "
                                + demanded.stripTrailingZeros().toPlainString()
                                + " y hay "
                                + current.stripTrailingZeros().toPlainString()
                                + " disponibles"));
            }
        });
    }

    private List<Invoice> buildInvoices(List<UUID> customerIds,
            Map<UUID, CustomerTerms> customerTerms,
            Map<UUID, Product> products, CreateBulkInvoicesRequest request,
            PaymentType paymentType, LocalDate issueDate, int year,
            int firstNumber, UUID createdBy, String createdByName) {
        List<Invoice> drafts = new ArrayList<>(customerIds.size());
        for (int index = 0; index < customerIds.size(); index++) {
            CustomerTerms customer = customerTerms.get(customerIds.get(index));
            List<InvoiceLine> lines = request.lines().stream()
                    .map(line -> toLine(line, products.get(line.productId())))
                    .toList();
            LocalDate dueDate = issueDate
                    .plusDays(customer.creditDays());
            InvoiceNumber number = InvoiceNumber.of(year,
                    firstNumber + index);
            drafts.add(Invoice.create(number, customer.id(), customer.name(),
                    customer.rif(), createdBy, createdByName, null, null,
                    List.of(), List.of(), paymentType, request.notes(), lines,
                    issueDate, dueDate));
        }
        return drafts;
    }

    private InvoiceLine toLine(
            CreateInvoiceRequest.InvoiceLineRequest line, Product product) {
        boolean sellByLot = Boolean.TRUE.equals(line.sellByLot());
        BigDecimal factor = lotFactor(line, product);
        List<InvoiceLineAllocation> allocations = line
                .warehouseAllocations().stream()
                .map(allocation -> InvoiceLineAllocation.create(
                        allocation.warehouseId(),
                        allocation.allocated().multiply(factor)))
                .toList();
        return InvoiceLine.create(product.id(), product.name(),
                product.code(), line.quantity(), line.unitPrice(), sellByLot,
                sellByLot ? product.lotType() : null,
                sellByLot ? product.unitsPerLot() : null,
                line.quantity().multiply(factor), allocations);
    }

    private BigDecimal lotFactor(
            CreateInvoiceRequest.InvoiceLineRequest line, Product product) {
        if (!Boolean.TRUE.equals(line.sellByLot())) {
            return BigDecimal.ONE;
        }
        if (product == null || !product.sellByLot()
                || product.unitsPerLot() == null) {
            throw new IllegalArgumentException(
                    "Product cannot be sold by lot: " + line.productId());
        }
        return BigDecimal.valueOf(product.unitsPerLot());
    }

    private List<InventoryGateway.Allocation> toAllocations(
            Map<StockKey, BigDecimal> required) {
        return required.entrySet().stream()
                .map(entry -> new InventoryGateway.Allocation(
                        entry.getKey().warehouseId(),
                        entry.getKey().productId(), entry.getValue()))
                .toList();
    }

    private void recordBatchSideEffects(List<Invoice> saved,
            UUID actorId) {
        if (saved.isEmpty()) {
            return;
        }
        Invoice first = saved.get(0);
        String label = saved.size() == 1
                ? first.getInvoiceNumber().value()
                : saved.size() + " facturas";
        activityNotifications.record(ActivityEvent.of(MODULE, "CREATE",
                "INVOICE", first.getId().value(), label, actorId));
        auditRecorder.record("sales", "INVOICE", first.getId().value(),
                label, "CREATE");
    }

    private BulkInvoiceResponse.InvoiceItem toItem(Invoice invoice) {
        return new BulkInvoiceResponse.InvoiceItem(invoice.getId().value(),
                invoice.getInvoiceNumber().value(), invoice.getCustomerId(),
                invoice.getCustomerName(), invoice.getPaymentType().name(),
                invoice.getIssueDate(), invoice.getDueDate());
    }

    private void requireUnique(List<UUID> ids, String field) {
        if (new LinkedHashSet<>(ids).size() != ids.size()) {
            throw new IllegalArgumentException(
                    "Duplicate ids are not allowed in " + field);
        }
    }

    private record StockKey(UUID warehouseId, UUID productId) {
    }
}

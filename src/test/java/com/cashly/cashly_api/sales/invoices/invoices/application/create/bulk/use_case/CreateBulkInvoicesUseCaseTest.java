package com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.use_case;

import com.cashly.cashly_api.platform.audit.application.ports.in.AuditRecorder;
import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityNotificationRecorder;
import com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.exceptions.BulkInvoiceValidationException;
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
import com.cashly.cashly_api.sales.invoices.invoices.domain.repository.InvoiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateBulkInvoicesUseCase")
class CreateBulkInvoicesUseCaseTest {

    @Mock
    private InvoiceRepository invoices;

    @Mock
    private BulkInvoiceCustomerGateway customers;

    @Mock
    private InvoiceCatalogGateway catalog;

    @Mock
    private StockAvailabilityGateway stock;

    @Mock
    private InventoryGateway inventory;

    @Mock
    private ActorIdentityGateway actors;

    @Mock
    private ActivityNotificationRecorder activityNotifications;

    @Mock
    private AuditRecorder auditRecorder;

    private CreateBulkInvoicesUseCase useCase;

    private final UUID actorId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();
    private final UUID warehouseId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new CreateBulkInvoicesUseCase(invoices, customers, catalog,
                stock, inventory, actors, activityNotifications, auditRecorder);
        org.mockito.Mockito.lenient().when(actors.requireActor(actorId))
                .thenReturn(new ActorIdentityGateway.Actor(actorId, "Admin"));
        org.mockito.Mockito.lenient().when(catalog.findProducts(any()))
                .thenReturn(Map.of(productId,
                        new Product(productId, "Product", "PRD-00001")));
    }

    @Test
    @DisplayName("creates one invoice per customer with its own due date in a single batch")
    void should_create_one_invoice_per_customer_in_batch() {
        UUID customerA = UUID.randomUUID();
        UUID customerB = UUID.randomUUID();
        when(customers.findByIds(List.of(customerA, customerB)))
                .thenReturn(Map.of(
                        customerA, terms(customerA, "Customer A", 30),
                        customerB, terms(customerB, "Customer B", 45)));
        when(stock.getAvailability(any()))
                .thenReturn(List.of(new Availability(warehouseId, productId,
                        new BigDecimal("100"))));
        when(invoices.reserveNextSequenceBlock(2026, 2)).thenReturn(100);
        when(invoices.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BulkInvoiceResponse response = useCase.execute(
                request(List.of(customerA, customerB), "CREDIT",
                        LocalDate.of(2026, 12, 4)),
                actorId);

        assertThat(response.invoices()).hasSize(2);
        assertThat(response.invoices().get(0).invoiceNumber())
                .isEqualTo("INV-2026-00100");
        assertThat(response.invoices().get(0).dueDate())
                .isEqualTo(LocalDate.of(2027, 1, 3));
        assertThat(response.invoices().get(1).invoiceNumber())
                .isEqualTo("INV-2026-00101");
        assertThat(response.invoices().get(1).dueDate())
                .isEqualTo(LocalDate.of(2027, 1, 18));

        verify(customers).findByIds(List.of(customerA, customerB));
        verify(catalog).findProducts(any());
        verify(invoices).reserveNextSequenceBlock(2026, 2);
        verify(invoices).saveAll(anyList());
    }

    @Test
    @DisplayName("reserves aggregate stock once for the whole batch")
    void should_reserve_aggregate_stock_once() {
        UUID customerA = UUID.randomUUID();
        UUID customerB = UUID.randomUUID();
        UUID customerC = UUID.randomUUID();
        when(customers.findByIds(any()))
                .thenReturn(Map.of(
                        customerA, terms(customerA, "Customer A", 30),
                        customerB, terms(customerB, "Customer B", 30),
                        customerC, terms(customerC, "Customer C", 30)));
        when(stock.getAvailability(any()))
                .thenReturn(List.of(new Availability(warehouseId, productId,
                        new BigDecimal("100"))));
        when(invoices.reserveNextSequenceBlock(anyInt(), anyInt()))
                .thenReturn(1);
        when(invoices.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        useCase.execute(request(List.of(customerA, customerB, customerC),
                "CASH", LocalDate.of(2026, 12, 4)), actorId);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<InventoryGateway.Allocation>> allocations = ArgumentCaptor
                .forClass(List.class);
        verify(inventory).reserveAllocations(allocations.capture());
        assertThat(allocations.getValue()).hasSize(1);
        assertThat(allocations.getValue().get(0).quantity())
                .isEqualByComparingTo("15");
    }

    @Test
    @DisplayName("converts lots to base units when reserving stock")
    void should_convert_lots_to_base_units() {
        UUID customerA = UUID.randomUUID();
        UUID customerB = UUID.randomUUID();
        when(customers.findByIds(any()))
                .thenReturn(Map.of(
                        customerA, terms(customerA, "Customer A", 30),
                        customerB, terms(customerB, "Customer B", 30)));
        when(catalog.findProducts(any()))
                .thenReturn(Map.of(productId, new Product(productId,
                        "Product", "PRD-00001", "UNIT", true, "BOX", 5)));
        when(stock.getAvailability(any()))
                .thenReturn(List.of(new Availability(warehouseId, productId,
                        new BigDecimal("100"))));
        when(invoices.reserveNextSequenceBlock(anyInt(), anyInt()))
                .thenReturn(1);
        when(invoices.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateBulkInvoicesRequest request = new CreateBulkInvoicesRequest(
                List.of(customerA, customerB), "CASH", null,
                LocalDate.of(2026, 12, 4),
                List.of(new CreateInvoiceRequest.InvoiceLineRequest(productId,
                        new BigDecimal("2"), new BigDecimal("50"),
                        List.of(new CreateInvoiceRequest.WarehouseAllocationRequest(
                                warehouseId, new BigDecimal("2"))),
                        true)));

        useCase.execute(request, actorId);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<InventoryGateway.Allocation>> allocations = ArgumentCaptor
                .forClass(List.class);
        verify(inventory).reserveAllocations(allocations.capture());
        assertThat(allocations.getValue()).hasSize(1);
        assertThat(allocations.getValue().get(0).quantity())
                .isEqualByComparingTo("20");
    }

    @Test
    @DisplayName("rejects the whole batch when a credit customer has no credit limit")
    void should_reject_credit_customer_without_credit_limit() {
        UUID customerA = UUID.randomUUID();
        UUID customerB = UUID.randomUUID();
        when(customers.findByIds(any()))
                .thenReturn(Map.of(
                        customerA, terms(customerA, "Customer A", 30),
                        customerB, terms(customerB, "Customer B", 30, 0)));
        when(stock.getAvailability(any())).thenReturn(List.of(
                new Availability(warehouseId, productId, new BigDecimal("100"))));

        assertThatThrownBy(() -> useCase.execute(
                request(List.of(customerA, customerB), "CREDIT",
                        LocalDate.of(2026, 12, 4)),
                actorId))
                .isInstanceOf(BulkInvoiceValidationException.class)
                .satisfies(exception -> {
                    var errors = ((BulkInvoiceValidationException) exception)
                            .errors();
                    assertThat(errors).anyMatch(error -> error.customerId()
                            .equals(customerB)
                            && error.code().equals("CUSTOMER_WITHOUT_CREDIT"));
                });

        verify(invoices, never()).reserveNextSequenceBlock(anyInt(), anyInt());
        verify(invoices, never()).saveAll(anyList());
        verify(inventory, never()).reserveAllocations(anyList());
    }

    @Test
    @DisplayName("rejects the batch when aggregate stock is insufficient")
    void should_reject_insufficient_aggregate_stock() {
        UUID customerA = UUID.randomUUID();
        UUID customerB = UUID.randomUUID();
        UUID customerC = UUID.randomUUID();
        when(customers.findByIds(any()))
                .thenReturn(Map.of(
                        customerA, terms(customerA, "Customer A", 30),
                        customerB, terms(customerB, "Customer B", 30),
                        customerC, terms(customerC, "Customer C", 30)));
        when(stock.getAvailability(any())).thenReturn(List.of(
                new Availability(warehouseId, productId,
                        new BigDecimal("12"))));

        assertThatThrownBy(() -> useCase.execute(
                request(List.of(customerA, customerB, customerC), "CASH",
                        LocalDate.of(2026, 12, 4)),
                actorId))
                .isInstanceOf(BulkInvoiceValidationException.class)
                .satisfies(exception -> {
                    var errors = ((BulkInvoiceValidationException) exception)
                            .errors();
                    assertThat(errors).anyMatch(error -> error.productId()
                            .equals(productId)
                            && warehouseId.equals(error.warehouseId())
                            && error.code().equals("INSUFFICIENT_STOCK")
                            && error.message().contains("15")
                            && error.message().contains("12"));
                });

        verify(invoices, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("rejects duplicated customer ids")
    void should_reject_duplicated_customer_ids() {
        UUID customerA = UUID.randomUUID();

        assertThatThrownBy(() -> useCase.execute(
                request(List.of(customerA, customerA), "CASH",
                        LocalDate.of(2026, 12, 4)),
                actorId))
                .isInstanceOf(IllegalArgumentException.class);

        verify(customers, never()).findByIds(any());
    }

    private CustomerTerms terms(UUID id, String name, int creditDays) {
        return terms(id, name, creditDays, 1000);
    }

    private CustomerTerms terms(UUID id, String name, int creditDays,
            int creditLimit) {
        return new CustomerTerms(id, name, "J-12345678-9", true, creditDays,
                BigDecimal.valueOf(creditLimit));
    }

    private CreateBulkInvoicesRequest request(List<UUID> customerIds,
            String paymentType, LocalDate issueDate) {
        return new CreateBulkInvoicesRequest(customerIds, paymentType, null,
                issueDate, List.of(new CreateInvoiceRequest.InvoiceLineRequest(
                        productId, new BigDecimal("5"), new BigDecimal("10.5"),
                        List.of(new CreateInvoiceRequest.WarehouseAllocationRequest(
                                warehouseId, new BigDecimal("5"))))));
    }
}

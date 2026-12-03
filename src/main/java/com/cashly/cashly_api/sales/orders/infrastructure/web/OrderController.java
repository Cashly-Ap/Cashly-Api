package com.cashly.cashly_api.sales.orders.infrastructure.web;

import com.cashly.cashly_api.sales.orders.application.cancel.request.CancelOrderRequest;
import com.cashly.cashly_api.sales.orders.application.convert_to_invoice.request.ConvertToInvoiceRequest;
import com.cashly.cashly_api.sales.orders.application.create.request.CreateOrderRequest;
import com.cashly.cashly_api.sales.orders.application.update.request.UpdateOrderRequest;
import com.cashly.cashly_api.sales.orders.application.convert_to_invoice.response.ConvertToInvoiceResponse;
import com.cashly.cashly_api.sales.orders.application.dto.response.OrderDetailResponse;
import com.cashly.cashly_api.sales.orders.application.dto.response.LinkedDocumentResponse;
import com.cashly.cashly_api.sales.orders.application.dto.response.OrderListResponse;
import com.cashly.cashly_api.sales.orders.application.ports.out.OrderLinkedDocumentsQuery;
import com.cashly.cashly_api.sales.orders.application.cancel.use_case.CancelOrderUseCase;
import com.cashly.cashly_api.sales.orders.application.confirm.use_case.ConfirmOrderUseCase;
import com.cashly.cashly_api.sales.orders.application.convert_to_invoice.use_case.ConvertToInvoiceUseCase;
import com.cashly.cashly_api.sales.orders.application.create.use_case.CreateOrderUseCase;
import com.cashly.cashly_api.sales.orders.application.delete.use_case.DeleteOrderUseCase;
import com.cashly.cashly_api.sales.orders.application.get.use_case.GetOrderByIdUseCase;
import com.cashly.cashly_api.sales.orders.application.list.use_case.GetOrdersUseCase;
import com.cashly.cashly_api.sales.orders.application.update.use_case.UpdateOrderUseCase;
import com.cashly.cashly_api.shared.domain.valueobjects.DocumentAction;
import com.cashly.cashly_api.shared.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderByIdUseCase getOrderByIdUseCase;
    private final GetOrdersUseCase getOrdersUseCase;
    private final UpdateOrderUseCase updateOrderUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final ConvertToInvoiceUseCase convertToInvoiceUseCase;
    private final DeleteOrderUseCase deleteOrderUseCase;
    private final OrderLinkedDocumentsQuery linkedDocuments;

    public OrderController(CreateOrderUseCase createOrderUseCase,
            GetOrderByIdUseCase getOrderByIdUseCase,
            GetOrdersUseCase getOrdersUseCase,
            UpdateOrderUseCase updateOrderUseCase,
            ConfirmOrderUseCase confirmOrderUseCase,
            CancelOrderUseCase cancelOrderUseCase,
            ConvertToInvoiceUseCase convertToInvoiceUseCase,
            DeleteOrderUseCase deleteOrderUseCase,
            OrderLinkedDocumentsQuery linkedDocuments) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderByIdUseCase = getOrderByIdUseCase;
        this.getOrdersUseCase = getOrdersUseCase;
        this.updateOrderUseCase = updateOrderUseCase;
        this.confirmOrderUseCase = confirmOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.convertToInvoiceUseCase = convertToInvoiceUseCase;
        this.deleteOrderUseCase = deleteOrderUseCase;
        this.linkedDocuments = linkedDocuments;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SALES_ORDERS_CREATE')")
    public ResponseEntity<OrderDetailResponse> create(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication) {
        UUID userId = UUID.fromString((String) authentication.getPrincipal());
        OrderDetailResponse response = createOrderUseCase.execute(request,
                userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SALES_ORDERS_VIEW_LIST')")
    public ResponseEntity<PageResponse<OrderListResponse>> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) List<String> status,
            @RequestParam(required = false) List<UUID> productId,
            @RequestParam(required = false) List<UUID> categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String orderBy,
            @RequestParam(defaultValue = "desc") String orderDir,
            @RequestParam(required = false) DocumentAction action) {
        return ResponseEntity.ok(getOrdersUseCase.executePage(fromDate, toDate,
                customerId, status, productId, categoryId, search, page,
                normalizeSize(size), orderBy, orderDir, action));
    }

    public ResponseEntity<PageResponse<OrderListResponse>> getAll(
            LocalDate fromDate, LocalDate toDate, UUID customerId,
            List<String> status, List<UUID> productId, List<UUID> categoryId, String orderBy,
            String orderDir) {
        return getAll(fromDate, toDate, customerId, status, productId,
                categoryId, null, 0, 100, orderBy, orderDir, null);
    }

    private static int normalizeSize(int size) {
        return Math.min(Math.max(size, 1), 100);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SALES_ORDERS_VIEW_DETAIL')")
    public ResponseEntity<OrderDetailResponse> getById(@PathVariable UUID id) {
        OrderDetailResponse order = getOrderByIdUseCase.execute(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{id}/lines")
    @PreAuthorize("hasAuthority('SALES_ORDERS_VIEW_DETAIL')")
    public ResponseEntity<List<OrderDetailResponse.OrderLineDetailResponse>> getLines(
            @PathVariable UUID id) {
        OrderDetailResponse order = getOrderByIdUseCase.execute(id);
        if (!"CONFIRMED".equals(order.status())) {
            throw new IllegalStateException(
                    "Only CONFIRMED orders can be used to create invoices");
        }
        return ResponseEntity.ok(order.lines());
    }

    @GetMapping("/{id}/linked-quotes")
    @PreAuthorize("hasAuthority('SALES_ORDERS_VIEW_DETAIL')")
    public ResponseEntity<PageResponse<LinkedDocumentResponse>> linkedQuotes(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return ResponseEntity.ok(linkedDocuments.findLinkedQuotes(id, page,
                normalizeSize(size), sort));
    }

    @GetMapping("/{id}/linked-invoices")
    @PreAuthorize("hasAuthority('SALES_ORDERS_VIEW_DETAIL')")
    public ResponseEntity<PageResponse<LinkedDocumentResponse>> linkedInvoices(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return ResponseEntity.ok(linkedDocuments.findLinkedInvoices(id, page,
                normalizeSize(size), sort));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SALES_ORDERS_EDIT')")
    public ResponseEntity<OrderDetailResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateOrderRequest request) {
        OrderDetailResponse order = updateOrderUseCase.execute(id, request);
        return ResponseEntity.ok(order);
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('SALES_ORDERS_CONFIRM')")
    public ResponseEntity<OrderDetailResponse> confirm(@PathVariable UUID id) {
        OrderDetailResponse order = confirmOrderUseCase.execute(id);
        return ResponseEntity.ok(order);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('SALES_ORDERS_CANCEL')")
    public ResponseEntity<OrderDetailResponse> cancel(@PathVariable UUID id,
            @Valid @RequestBody CancelOrderRequest request) {
        OrderDetailResponse order = cancelOrderUseCase.execute(id, request);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{id}/convert-to-invoice")
    @PreAuthorize("hasAuthority('SALES_ORDERS_CONVERT_TO_INVOICE')")
    public ResponseEntity<ConvertToInvoiceResponse> convertToInvoice(
            @PathVariable UUID id,
            @Valid @RequestBody ConvertToInvoiceRequest request,
            Authentication authentication) {
        UUID userId = UUID.fromString((String) authentication.getPrincipal());
        ConvertToInvoiceResponse response = convertToInvoiceUseCase.execute(id,
                request, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SALES_ORDERS_DELETE')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteOrderUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}

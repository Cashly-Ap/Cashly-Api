package com.cashly.cashly_api.sales.invoices.invoices.application.mappers;

import com.cashly.cashly_api.sales.invoices.invoices.application.dto.response.InvoiceDetailResponse;
import com.cashly.cashly_api.sales.invoices.invoices.application.dto.response.InvoiceListResponse;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.Invoice;
import com.cashly.cashly_api.sales.invoices.invoices.domain.entity.InvoiceLine;
import com.cashly.cashly_api.sales.invoices.invoices.application.ports.out.StockAvailabilityGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.time.LocalDate;

public class InvoiceMapper {

    public record WarehouseProductKey(UUID warehouseId, UUID productId) {
    }

    public record WarehouseEnrichment(String code, String name,
            BigDecimal availableStock) {
    }

    private InvoiceMapper() {
    }

    public static InvoiceDetailResponse toDetailResponse(Invoice invoice,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks,
            Map<WarehouseProductKey, BigDecimal> thisInvoiceAllocations) {
        return toDetailResponse(invoice, enrichmentMap, productStocks,
                thisInvoiceAllocations, Map.of(), BigDecimal.ZERO,
                BigDecimal.ZERO, List.of(), List.of(), false, false);
    }

    public static InvoiceDetailResponse toDetailResponse(Invoice invoice,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks,
            Map<WarehouseProductKey, BigDecimal> thisInvoiceAllocations,
            Map<UUID, String> baseUnits,
            BigDecimal creditApplied, BigDecimal debitApplied,
            List<InvoiceDetailResponse.NoteInfo> notes,
            List<InvoiceDetailResponse.ReturnDetail> returns,
            boolean hasLinkedOrders, boolean hasLinkedQuotes) {
        List<InvoiceDetailResponse.InvoiceLineDetailResponse> lineResponses = invoice
                .getLines().stream().map(line -> toLineDetailResponse(line,
                        enrichmentMap, productStocks, thisInvoiceAllocations,
                        baseUnits))
                .toList();

        BigDecimal total;
        if (invoice.getReturnStatus() != null
                && invoice.getReturnStatus().name().equals("FULL")) {
            total = BigDecimal.ZERO;
        } else {
            total = invoice.calculateTotal(creditApplied, debitApplied);
        }

        String returnStatus = invoice.getReturnStatus() != null
                ? invoice.getReturnStatus().name()
                : null;

        return new InvoiceDetailResponse(invoice.getId().value(),
                invoice.getInvoiceNumber().value(), invoice.getCustomerId(),
                invoice.getCustomerName(), invoice.getCustomerRif(),
                invoice.getCreatedBy(), invoice.getCreatedByName(),
                invoice.getOrderId(), invoice.getOrderNumber(),
                invoice.getStatus().name(), invoice.getStatus().label(),
                invoice.getPaymentType().name(), invoice.getNotes(),
                invoice.getSubtotal(), creditApplied, debitApplied, total,
                notes, invoice.getCancelledAt(), invoice.getCancelledReason(),
                invoice.getCreatedAt(), invoice.getUpdatedAt(),
                invoice.getIssueDate(), invoice.getDueDate(), lineResponses,
                invoice.getReturnedTotal(), returnStatus, returns,
                hasLinkedOrders, hasLinkedQuotes);
    }

    public static InvoiceDetailResponse toDetailResponse(Invoice invoice,
            BigDecimal creditApplied, BigDecimal debitApplied,
            List<InvoiceDetailResponse.NoteInfo> notes) {
        return toDetailResponse(invoice, Map.of(), Map.of(), Map.of(),
                Map.of(), creditApplied, debitApplied, notes, List.of(),
                false, false);
    }

    public static InvoiceDetailResponse toDetailResponse(Invoice invoice,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks) {
        return toDetailResponse(invoice, enrichmentMap, productStocks,
                Map.of());
    }

    public static InvoiceDetailResponse toDetailResponse(Invoice invoice) {
        return toDetailResponse(invoice, Map.of(), Map.of(), Map.of());
    }

    public static InvoiceListResponse toListResponse(Invoice invoice,
            Map<UUID, BigDecimal> paidAmountByInvoiceId,
            Map<UUID, BigDecimal> debitAppliedByInvoiceId,
            Map<UUID, BigDecimal> creditAppliedByInvoiceId) {
        String returnStatus = invoice.getReturnStatus() != null
                ? invoice.getReturnStatus().name()
                : null;

        BigDecimal creditApplied = creditAppliedByInvoiceId
                .getOrDefault(invoice.getId().value(), BigDecimal.ZERO);
        BigDecimal debitApplied = debitAppliedByInvoiceId
                .getOrDefault(invoice.getId().value(), BigDecimal.ZERO);

        BigDecimal total;
        if (invoice.getReturnStatus() != null
                && invoice.getReturnStatus().name().equals("FULL")) {
            total = BigDecimal.ZERO;
        } else {
            total = invoice.calculateTotal(creditApplied, debitApplied);
        }

        BigDecimal paidAmount = paidAmountByInvoiceId
                .getOrDefault(invoice.getId().value(), BigDecimal.ZERO);
        boolean overdue = invoice.getDueDate() != null
                && invoice.getDueDate().isBefore(LocalDate.now())
                && (invoice.getStatus().name().equals("PENDING_PAYMENT")
                        || invoice.getStatus().name().equals("PARTIALLY_PAID"));

        return new InvoiceListResponse(invoice.getId().value(),
                invoice.getInvoiceNumber().value(), invoice.getCustomerId(),
                invoice.getCustomerName(), invoice.getStatus().name(),
                invoice.getStatus().label(), invoice.getPaymentType().name(),
                invoice.getSubtotal(), total, paidAmount, creditApplied,
                debitApplied, invoice.getLines().size(), invoice.getOrderId(),
                invoice.getOrderNumber(), invoice.getCreatedAt(),
                invoice.getIssueDate(), invoice.getDueDate(), returnStatus,
                overdue);
    }

    private static InvoiceDetailResponse.InvoiceLineDetailResponse toLineDetailResponse(
            InvoiceLine line,
            Map<WarehouseProductKey, WarehouseEnrichment> enrichmentMap,
            Map<UUID, List<StockAvailabilityGateway.WarehouseStockInfo>> productStocks,
            Map<WarehouseProductKey, BigDecimal> thisInvoiceAllocations,
            Map<UUID, String> baseUnits) {
        List<StockAvailabilityGateway.WarehouseStockInfo> stocks = productStocks
                .getOrDefault(line.getProductId(), List.of());

        List<InvoiceDetailResponse.WarehouseAllocationResponse> allocationDetails = line
                .getAllocations().stream().map(allocation -> {
                    WarehouseProductKey key = new WarehouseProductKey(
                            allocation.getWarehouseId(), line.getProductId());
                    WarehouseEnrichment enrichment = enrichmentMap.get(key);
                    StockAvailabilityGateway.WarehouseStockInfo stock = stocks
                            .stream()
                            .filter(item -> item.warehouseId()
                                    .equals(allocation.getWarehouseId()))
                            .findFirst().orElse(null);
                    String code = enrichment != null
                            ? enrichment.code()
                            : stock != null ? stock.warehouseCode() : null;
                    String name = enrichment != null
                            ? enrichment.name()
                            : stock != null ? stock.warehouseName() : null;
                    BigDecimal thisAllocation = thisInvoiceAllocations
                            .getOrDefault(key, BigDecimal.ZERO);
                    BigDecimal quantity = stock != null
                            ? stock.quantity()
                            : thisAllocation;
                    BigDecimal reserved = stock != null
                            ? stock.reserved()
                            : BigDecimal.ZERO;
                    BigDecimal available = stock != null
                            ? stock.available()
                            : enrichment != null
                                    ? enrichment.availableStock()
                                    : BigDecimal.ZERO;
                    return new InvoiceDetailResponse.WarehouseAllocationResponse(
                            allocation.getId(), allocation.getWarehouseId(),
                            code, name, quantity, reserved, available,
                            allocation.getAllocated());
                }).toList();

        return new InvoiceDetailResponse.InvoiceLineDetailResponse(
                line.getId().value(), line.getProductId(),
                line.getProductName(), line.getProductCode(),
                baseUnits.getOrDefault(line.getProductId(), "UNIT"),
                line.getQuantity(), line.getUnitPrice(), line.getLineTotal(),
                allocationDetails, line.getReturnedQuantity(),
                line.isSellByLot(), line.getLotType(), line.getUnitsPerLot(),
                line.getBaseQuantity());
    }
}

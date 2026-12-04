package com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.exceptions;

import java.util.List;
import java.util.UUID;

public class BulkInvoiceValidationException extends RuntimeException {

    public static final String CODE = "BULK_INVOICE_VALIDATION_FAILED";

    private final List<BulkInvoiceError> errors;

    public BulkInvoiceValidationException(List<BulkInvoiceError> errors) {
        super("Bulk invoice validation failed");
        this.errors = List.copyOf(errors);
    }

    public List<BulkInvoiceError> errors() {
        return errors;
    }

    public record BulkInvoiceError(UUID customerId, UUID productId,
            UUID warehouseId, String code, String message) {
    }
}

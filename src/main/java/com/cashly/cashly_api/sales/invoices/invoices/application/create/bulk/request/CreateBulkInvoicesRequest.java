package com.cashly.cashly_api.sales.invoices.invoices.application.create.bulk.request;

import com.cashly.cashly_api.sales.invoices.invoices.application.create.request.CreateInvoiceRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateBulkInvoicesRequest(
        @NotEmpty(message = "At least two customers are required") @Size(min = 2, max = 100, message = "Customer count must be between 2 and 100") @Valid List<@NotNull(message = "Customer is required") UUID> customerIds,

        @NotBlank(message = "Payment type is required") @Pattern(regexp = "CASH|CREDIT", message = "Payment type must be CASH or CREDIT") String paymentType,

        @Size(max = 1000, message = "Notes must be at most 1000 characters") String notes,

        LocalDate issueDate,

        @NotEmpty(message = "At least one invoice line is required") @Valid List<CreateInvoiceRequest.InvoiceLineRequest> lines) {
}

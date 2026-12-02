package com.cashly.cashly_api.finance.treasury.receivables.application.customer_invoices.use_case;

import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.CustomerInvoiceDebtResponse;
import com.cashly.cashly_api.finance.treasury.receivables.application.ports.out.ReceivablesQueryGateway;
import com.cashly.cashly_api.shared.dto.PageResponse;

import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetCustomerInvoicesUseCase {

    private final ReceivablesQueryGateway receivablesRepository;

    public GetCustomerInvoicesUseCase(
            ReceivablesQueryGateway receivablesRepository) {
        this.receivablesRepository = receivablesRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerInvoiceDebtResponse> execute(UUID customerId,
            String search, java.util.List<String> statuses, String paymentType,
            String dueStatus, String returnStatus, java.time.LocalDate dateFrom,
            java.time.LocalDate dateTo, int page, int size) {
        PageResponse<CustomerInvoiceDebtResponse> result = receivablesRepository
                .findCustomerInvoices(customerId, search, statuses, paymentType,
                        dueStatus, returnStatus, dateFrom, dateTo, page, size);
        return result;
    }
}

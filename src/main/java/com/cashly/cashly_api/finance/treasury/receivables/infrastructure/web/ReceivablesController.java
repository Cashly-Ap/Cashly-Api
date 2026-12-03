package com.cashly.cashly_api.finance.treasury.receivables.infrastructure.web;

import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.CustomerDebtOverviewResponse;
import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.CustomerDebtSummaryResponse;
import com.cashly.cashly_api.finance.treasury.receivables.application.dto.response.ReceivablesSummaryResponse;
import com.cashly.cashly_api.finance.treasury.receivables.application.customer_debt.use_case.GetCustomerDebtOverviewUseCase;
import com.cashly.cashly_api.finance.treasury.receivables.application.customer_debt.use_case.GetCustomerDebtUseCase;
import com.cashly.cashly_api.finance.treasury.receivables.application.customer_invoices.use_case.GetCustomerInvoicesUseCase;
import com.cashly.cashly_api.finance.treasury.receivables.application.payment_history.use_case.GetPaymentHistoryUseCase;
import com.cashly.cashly_api.finance.treasury.receivables.application.summary.use_case.GetReceivablesSummaryUseCase;
import com.cashly.cashly_api.finance.treasury.receivables.application.customer_debt.use_case.SearchCustomerDebtUseCase;
import com.cashly.cashly_api.shared.dto.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/receivables")
public class ReceivablesController {

    private final GetReceivablesSummaryUseCase getReceivablesSummaryUseCase;
    private final SearchCustomerDebtUseCase searchCustomerDebtUseCase;
    private final GetCustomerDebtUseCase getCustomerDebtUseCase;
    private final GetCustomerDebtOverviewUseCase getCustomerDebtOverviewUseCase;
    private final GetCustomerInvoicesUseCase getCustomerInvoicesUseCase;
    private final GetPaymentHistoryUseCase getPaymentHistoryUseCase;

    public ReceivablesController(
            GetReceivablesSummaryUseCase getReceivablesSummaryUseCase,
            SearchCustomerDebtUseCase searchCustomerDebtUseCase,
            GetCustomerDebtUseCase getCustomerDebtUseCase,
            GetCustomerDebtOverviewUseCase getCustomerDebtOverviewUseCase,
            GetCustomerInvoicesUseCase getCustomerInvoicesUseCase,
            GetPaymentHistoryUseCase getPaymentHistoryUseCase) {
        this.getReceivablesSummaryUseCase = getReceivablesSummaryUseCase;
        this.searchCustomerDebtUseCase = searchCustomerDebtUseCase;
        this.getCustomerDebtUseCase = getCustomerDebtUseCase;
        this.getCustomerDebtOverviewUseCase = getCustomerDebtOverviewUseCase;
        this.getCustomerInvoicesUseCase = getCustomerInvoicesUseCase;
        this.getPaymentHistoryUseCase = getPaymentHistoryUseCase;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('FINANCE_TREASURY_RECEIVABLES_VIEW_LIST')")
    public ResponseEntity<ReceivablesSummaryResponse> getSummary() {
        ReceivablesSummaryResponse response = getReceivablesSummaryUseCase
                .execute();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customers")
    @PreAuthorize("hasAuthority('FINANCE_TREASURY_RECEIVABLES_VIEW_LIST')")
    public ResponseEntity<PageResponse<?>> getCustomersWithDebt(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) com.cashly.cashly_api.finance.treasury.receivables.application.customer_debt.use_case.CustomerDebtAction action) {
        PageResponse<?> response = action == null
                ? searchCustomerDebtUseCase.execute(search, page, size, sort)
                : searchCustomerDebtUseCase.execute(search, page, size, sort,
                        action);
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<PageResponse<?>> getCustomersWithDebt(String search,
            int page, int size, String sort) {
        return getCustomersWithDebt(search, page, size, sort, null);
    }

    @GetMapping("/customers/{id}")
    @PreAuthorize("hasAuthority('FINANCE_TREASURY_RECEIVABLES_VIEW_DEBT')")
    public ResponseEntity<CustomerDebtSummaryResponse> getCustomerDebt(
            @PathVariable UUID id) {
        CustomerDebtSummaryResponse response = getCustomerDebtUseCase
                .execute(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customers/{id}/overview")
    @PreAuthorize("hasAuthority('FINANCE_TREASURY_RECEIVABLES_VIEW_DEBT')")
    public ResponseEntity<CustomerDebtOverviewResponse> getCustomerDebtOverview(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int invoicePage,
            @RequestParam(defaultValue = "20") int invoiceSize,
            @RequestParam(defaultValue = "0") int txPage,
            @RequestParam(defaultValue = "10") int txSize,
            @RequestParam(defaultValue = "ALL") String txType) {
        return ResponseEntity.ok(getCustomerDebtOverviewUseCase.execute(id,
                invoicePage, invoiceSize, txPage, txSize, txType));
    }

    @GetMapping("/customers/{id}/invoices")
    @PreAuthorize("hasAuthority('FINANCE_TREASURY_RECEIVABLES_VIEW_DEBT')")
    public ResponseEntity<PageResponse<?>> getCustomerInvoices(
            @PathVariable UUID id,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) java.util.List<String> status,
            @RequestParam(required = false) String paymentType,
            @RequestParam(required = false) String dueStatus,
            @RequestParam(required = false) String returnStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<?> response = getCustomerInvoicesUseCase.execute(id,
                search, status, paymentType, dueStatus, returnStatus, dateFrom,
                dateTo, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/payments/history")
    @PreAuthorize("hasAuthority('FINANCE_TREASURY_RECEIVABLES_VIEW_DEBT')")
    public ResponseEntity<PageResponse<?>> getPaymentHistory(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<?> response = getPaymentHistoryUseCase.execute(search,
                page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customers/{id}/payment-history")
    @PreAuthorize("hasAuthority('FINANCE_TREASURY_RECEIVABLES_VIEW_DEBT')")
    public ResponseEntity<PageResponse<?>> getCustomerPaymentHistory(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID invoiceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        PageResponse<?> response = getPaymentHistoryUseCase.execute(id,
                invoiceId, page, size);
        return ResponseEntity.ok(response);
    }
}

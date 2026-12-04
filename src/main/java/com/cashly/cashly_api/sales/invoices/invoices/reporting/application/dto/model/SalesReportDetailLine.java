package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model;

import java.math.BigDecimal;

public record SalesReportDetailLine(String groupKey, String code, String label,
        long invoiceCount, BigDecimal quantity, BigDecimal returnedQuantity,
        BigDecimal grossTotal, BigDecimal returns, BigDecimal netTotal) {
}

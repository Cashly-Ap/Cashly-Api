package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model;

import java.math.BigDecimal;

public record TopProductReportRow(int rank, String productId, String code,
        String name, long invoiceCount, BigDecimal quantity,
        BigDecimal returnedQuantity, BigDecimal stockQuantity,
        BigDecimal grossTotal, BigDecimal returns, BigDecimal netTotal) {
}

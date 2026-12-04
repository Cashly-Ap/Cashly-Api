package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportData;

public interface SalesReportPdfPort {
    byte[] generatePdf(SalesReportData data);
}

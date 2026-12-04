package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportFilter;

public interface SalesReportQueryGateway {
    SalesReportData query(SalesReportFilter filter);
}

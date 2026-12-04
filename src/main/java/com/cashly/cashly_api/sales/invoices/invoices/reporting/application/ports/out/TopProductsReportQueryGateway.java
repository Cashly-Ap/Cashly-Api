package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportData;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.TopProductReportFilter;

public interface TopProductsReportQueryGateway {
    TopProductReportData query(TopProductReportFilter filter);
}

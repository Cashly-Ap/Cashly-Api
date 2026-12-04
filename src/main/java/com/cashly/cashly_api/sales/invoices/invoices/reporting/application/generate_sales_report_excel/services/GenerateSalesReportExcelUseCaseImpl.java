package com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_excel.services;

import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.dto.model.SalesReportFilter;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.generate_sales_report_excel.use_case.GenerateSalesReportExcelUseCase;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportExcelPort;
import com.cashly.cashly_api.sales.invoices.invoices.reporting.application.ports.out.SalesReportQueryGateway;

public class GenerateSalesReportExcelUseCaseImpl
        implements
            GenerateSalesReportExcelUseCase {

    private final SalesReportQueryGateway query;
    private final SalesReportExcelPort excelPort;

    public GenerateSalesReportExcelUseCaseImpl(SalesReportQueryGateway query,
            SalesReportExcelPort excelPort) {
        this.query = query;
        this.excelPort = excelPort;
    }

    @Override
    public byte[] execute(SalesReportFilter filter) {
        return excelPort.generateExcel(query.query(filter));
    }
}

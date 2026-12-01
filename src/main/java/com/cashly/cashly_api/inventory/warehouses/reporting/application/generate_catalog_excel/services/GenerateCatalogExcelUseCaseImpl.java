package com.cashly.cashly_api.inventory.warehouses.reporting.application.generate_catalog_excel.services;

import com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model.CatalogPdfQuery;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model.CatalogReportQuery;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.generate_catalog_excel.use_case.GenerateCatalogExcelUseCase;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.ports.out.CatalogExcelPort;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.ports.out.CatalogReportRepositoryPort;

public class GenerateCatalogExcelUseCaseImpl
        implements GenerateCatalogExcelUseCase {

    private final CatalogReportRepositoryPort repositoryPort;
    private final CatalogExcelPort excelPort;

    public GenerateCatalogExcelUseCaseImpl(
            CatalogReportRepositoryPort repositoryPort,
            CatalogExcelPort excelPort) {
        this.repositoryPort = repositoryPort;
        this.excelPort = excelPort;
    }

    @Override
    public byte[] execute(CatalogPdfQuery query) {
        CatalogReportQuery reportQuery = new CatalogReportQuery(query.search(),
                query.categoryIds(), query.warehouseIds(), query.composite(),
                query.withStock(), query.lowStock(), 0, 10000);
        return excelPort.generateExcel(
                repositoryPort.findCatalog(reportQuery).content());
    }
}

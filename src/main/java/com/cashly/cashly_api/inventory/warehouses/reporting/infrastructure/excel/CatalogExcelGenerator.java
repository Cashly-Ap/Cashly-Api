package com.cashly.cashly_api.inventory.warehouses.reporting.infrastructure.excel;

import com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.response.CatalogReportResponse;
import com.cashly.cashly_api.inventory.warehouses.reporting.application.ports.out.CatalogExcelPort;
import com.cashly.cashly_api.shared.infrastructure.i18n.ReportMessages;
import com.cashly.cashly_api.shared.infrastructure.format.QuantityFormatter;
import com.cashly.cashly_api.shared.domain.services.CompanyFeatureFlags;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class CatalogExcelGenerator implements CatalogExcelPort {

    private final CompanyFeatureFlags flags;

    public CatalogExcelGenerator() {
        this(CompanyFeatureFlags.allEnabled());
    }

    public CatalogExcelGenerator(CompanyFeatureFlags flags) {
        this.flags = flags != null ? flags : CompanyFeatureFlags.allEnabled();
    }

    private static String[] headers() {
        return new String[]{
                ReportMessages.text("inventory.warehouses.reports.product"),
                ReportMessages.text("inventory.warehouses.reports.sku"),
                ReportMessages.text("inventory.warehouses.reports.category"),
                ReportMessages.text("inventory.warehouses.reports.type"),
                ReportMessages.text("inventory.warehouses.reports.stock"),
                ReportMessages.text("inventory.warehouses.reports.minimumStock"),
                ReportMessages.text("inventory.warehouses.reports.status")};
    }

    @Override
    public byte[] generateExcel(List<CatalogReportResponse> items) {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            Sheet sheet = workbook.createSheet(ReportMessages
                    .text("inventory.warehouses.reports.productsReport"));
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle cellStyle = createCellStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(ReportMessages
                    .text("inventory.warehouses.reports.productsReport"));
            titleCell.setCellStyle(createTitleStyle(workbook));
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0,
                    0, 0, headers().length - 1));

            Row dateRow = sheet.createRow(1);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue(ReportMessages
                    .text("inventory.warehouses.reports.generatedOn")
                    + LocalDate.now().format(ReportMessages.dateFormatter()));
            dateCell.setCellStyle(dateStyle);

            Row headerRow = sheet.createRow(3);
            for (int i = 0; i < headers().length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers()[i]);
                cell.setCellStyle(headerStyle);
            }

            for (int i = 0; i < items.size(); i++) {
                Row row = sheet.createRow(4 + i);
                CatalogReportResponse item = items.get(i);
                createStringCell(row, 0, item.productName(), cellStyle);
                createStringCell(row, 1, item.sku(), cellStyle);
                createStringCell(row, 2, item.categoryName(), cellStyle);
                createStringCell(row, 3, Boolean.TRUE.equals(item.composite())
                        ? ReportMessages.text(
                                "inventory.warehouses.reports.composite")
                        : ReportMessages.text(
                                "inventory.warehouses.reports.simple"),
                        cellStyle);
                createStringCell(row, 4,
                        QuantityFormatter.format(item.quantity(),
                                item.baseUnit(), flags.unitsEnabled()),
                        cellStyle);
                createStringCell(row, 5,
                        QuantityFormatter.format(item.minimumStock(),
                                item.baseUnit(), flags.unitsEnabled()),
                        cellStyle);
                createStringCell(row, 6, Boolean.TRUE.equals(item.active())
                        ? ReportMessages.text(
                                "inventory.warehouses.reports.active")
                        : ReportMessages.text(
                                "inventory.warehouses.reports.inactive"),
                        cellStyle);
            }

            sheet.setColumnWidth(0, 8000);
            sheet.setColumnWidth(1, 4000);
            sheet.setColumnWidth(2, 6000);
            sheet.setColumnWidth(3, 4000);
            sheet.setColumnWidth(4, 4000);
            sheet.setColumnWidth(5, 5000);
            sheet.setColumnWidth(6, 4000);

            workbook.write(baos);
        } catch (IOException e) {
            throw new RuntimeException("Error generating catalog Excel", e);
        } finally {
            workbook.dispose();
        }
        return baos.toByteArray();
    }

    private CellStyle createTitleStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        return style;
    }

    private CellStyle createDateStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        return style;
    }

    private CellStyle createHeaderStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 10);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.BLACK.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createCellStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private void createStringCell(Row row, int col, String value,
            CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private void createNumericCell(Row row, int col, double value,
            CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}

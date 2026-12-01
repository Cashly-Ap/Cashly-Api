package com.cashly.cashly_api.catalog.products.reporting.application.generate_commercial_catalog_pdf.services;

import org.junit.jupiter.api.Tag;

import com.cashly.cashly_api.catalog.products.reporting.application.dto.response.CommercialCatalogResponse;
import com.cashly.cashly_api.catalog.products.reporting.application.ports.out.CommercialCatalogPdfPort;
import com.cashly.cashly_api.catalog.products.reporting.application.ports.out.CommercialCatalogRepositoryPort;
import com.cashly.cashly_api.catalog.products.reporting.application.dto.query.model.CommercialCatalogQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GenerateCommercialCatalogPdfUseCaseImpl Unit Tests")
@Tag("slow")
class GenerateCommercialCatalogPdfUseCaseImplTest {

    @Mock
    private CommercialCatalogRepositoryPort repositoryPort;

    @Mock
    private CommercialCatalogPdfPort pdfPort;

    @InjectMocks
    private GenerateCommercialCatalogPdfUseCaseImpl useCase;

    @Test
    @DisplayName("should generate commercial catalog PDF from query")
    void should_generate_commercial_catalog_pdf() {
        CommercialCatalogQuery query = new CommercialCatalogQuery("test",
                List.of(UUID.randomUUID()), List.of(UUID.randomUUID()),
                UUID.randomUUID(), true, true);
        CommercialCatalogResponse item = new CommercialCatalogResponse(
                UUID.randomUUID(), "Product", "SKU", "Desc", "photo.jpg",
                UUID.randomUUID(), "Category", null, null, null, null, null);
        List<CommercialCatalogResponse> items = List.of(item);
        byte[] expectedPdf = "PDF".getBytes();

        when(repositoryPort.findCatalog(query)).thenReturn(items);
        when(pdfPort.generatePdf(items, true)).thenReturn(expectedPdf);

        byte[] result = useCase.execute(query);

        assertArrayEquals(expectedPdf, result);
        verify(repositoryPort).findCatalog(query);
        verify(pdfPort).generatePdf(items, true);
    }

    @Test
    @DisplayName("should generate commercial catalog PDF with empty result")
    void should_generate_commercial_catalog_pdf_with_empty_result() {
        CommercialCatalogQuery query = new CommercialCatalogQuery(null, null,
                null, null, null, true);
        List<CommercialCatalogResponse> items = List.of();
        byte[] expectedPdf = "Empty PDF".getBytes();

        when(repositoryPort.findCatalog(query)).thenReturn(items);
        when(pdfPort.generatePdf(items, true)).thenReturn(expectedPdf);

        byte[] result = useCase.execute(query);

        assertArrayEquals(expectedPdf, result);
        verify(repositoryPort).findCatalog(query);
        verify(pdfPort).generatePdf(items, true);
    }
}

package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CatalogPdfQuery Unit Tests")
class CatalogPdfQueryTest {

    @Test
    @DisplayName("should create query with all fields")
    void should_create_query_with_all_fields() {
        UUID categoryId = UUID.randomUUID();
        UUID warehouseId = UUID.randomUUID();
        List<UUID> categoryIds = List.of(categoryId);
        List<UUID> warehouseIds = List.of(warehouseId);

        var query = new CatalogPdfQuery("search term", categoryIds, warehouseIds,
                true, true, false);

        assertEquals("search term", query.search());
        assertEquals(categoryIds, query.categoryIds());
        assertEquals(warehouseIds, query.warehouseIds());
        assertTrue(query.composite());
        assertTrue(query.withStock());
        assertFalse(query.lowStock());
    }

    @Test
    @DisplayName("should create query with null values")
    void should_create_query_with_null_values() {
        var query = new CatalogPdfQuery(null, null, null, null, null, null);

        assertNull(query.search());
        assertNull(query.categoryIds());
        assertNull(query.warehouseIds());
        assertNull(query.composite());
        assertNull(query.withStock());
        assertNull(query.lowStock());
    }
}

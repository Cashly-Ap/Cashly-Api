package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StockPdfQuery Unit Tests")
class StockPdfQueryTest {

    @Test
    @DisplayName("should create query with all fields")
    void should_create_query_with_all_fields() {
        UUID warehouseId = UUID.randomUUID();
        List<UUID> warehouseIds = List.of(warehouseId);
        UUID categoryId = UUID.randomUUID();

        var query = new StockPdfQuery(warehouseIds, categoryId, true, true);

        assertEquals(warehouseIds, query.warehouseIds());
        assertEquals(categoryId, query.categoryId());
        assertTrue(query.withStock());
        assertTrue(query.lowStock());
    }

    @Test
    @DisplayName("should create query with null values")
    void should_create_query_with_null_values() {
        var query = new StockPdfQuery(null, null, null, null);

        assertNull(query.warehouseIds());
        assertNull(query.categoryId());
        assertNull(query.withStock());
        assertNull(query.lowStock());
    }
}

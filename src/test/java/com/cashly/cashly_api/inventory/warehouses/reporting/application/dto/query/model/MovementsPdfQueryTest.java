package com.cashly.cashly_api.inventory.warehouses.reporting.application.dto.query.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MovementsPdfQuery Unit Tests")
class MovementsPdfQueryTest {

    @Test
    @DisplayName("should create query with all fields")
    void should_create_query_with_all_fields() {
        UUID warehouseId = UUID.randomUUID();
        List<UUID> warehouseIds = List.of(warehouseId);
        UUID productId = UUID.randomUUID();
        List<UUID> categoryIds = List.of(UUID.randomUUID());
        List<String> movementTypes = List.of("ENTRY", "EXIT");
        LocalDate dateFrom = LocalDate.of(2026, 1, 1);
        LocalDate dateTo = LocalDate.of(2026, 12, 31);

        var query = new MovementsPdfQuery(warehouseIds, productId, categoryIds,
                movementTypes, dateFrom, dateTo);

        assertEquals(warehouseIds, query.warehouseIds());
        assertEquals(productId, query.productId());
        assertEquals(categoryIds, query.categoryIds());
        assertEquals(movementTypes, query.movementTypes());
        assertEquals(dateFrom, query.dateFrom());
        assertEquals(dateTo, query.dateTo());
    }

    @Test
    @DisplayName("should create query with null values")
    void should_create_query_with_null_values() {
        var query = new MovementsPdfQuery(null, null, null, null, null, null);

        assertNull(query.warehouseIds());
        assertNull(query.productId());
        assertNull(query.categoryIds());
        assertNull(query.movementTypes());
        assertNull(query.dateFrom());
        assertNull(query.dateTo());
    }
}

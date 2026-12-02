package com.cashly.cashly_api.inventory.warehouses.stock.application.movements.model;

import com.cashly.cashly_api.inventory.warehouses.stock.domain.valueobjects.MovementType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StockMovementFilterTest {

    @Test
    void defaultsToNoGroupingAndBlankSearch() {
        StockMovementFilter filter = new StockMovementFilter(null, null, null,
                null, null, 0, 20, null);

        assertThat(filter.groupBy()).isEqualTo(StockMovementGroupBy.NONE);
        assertThat(filter.search()).isEmpty();
        assertThat(filter.warehouseIds()).isEmpty();
        assertThat(filter.productIds()).isEmpty();
        assertThat(filter.categoryIds()).isEmpty();
        assertThat(filter.movementTypes()).isEmpty();
    }

    @Test
    void trimsSearchAndKeepsEveryFilter() {
        UUID warehouseId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        StockMovementFilter filter = new StockMovementFilter(
                List.of(warehouseId), List.of(productId), null,
                List.of(MovementType.EXIT), "  BOLT  ", 1, 25,
                StockMovementGroupBy.PRODUCT);

        assertThat(filter.warehouseIds()).containsExactly(warehouseId);
        assertThat(filter.productIds()).containsExactly(productId);
        assertThat(filter.movementTypes()).containsExactly(MovementType.EXIT);
        assertThat(filter.search()).isEqualTo("BOLT");
        assertThat(filter.page()).isEqualTo(1);
        assertThat(filter.size()).isEqualTo(25);
        assertThat(filter.groupBy()).isEqualTo(StockMovementGroupBy.PRODUCT);
    }

    @Test
    void acceptsSeveralValuesPerFilter() {
        UUID firstWarehouse = UUID.randomUUID();
        UUID secondWarehouse = UUID.randomUUID();

        StockMovementFilter filter = new StockMovementFilter(
                List.of(firstWarehouse, secondWarehouse), null, null,
                List.of(MovementType.ENTRY, MovementType.EXIT), 0, 20);

        assertThat(filter.warehouseIds())
                .containsExactly(firstWarehouse, secondWarehouse);
        assertThat(filter.movementTypes())
                .containsExactly(MovementType.ENTRY, MovementType.EXIT);
        assertThat(filter.groupBy()).isEqualTo(StockMovementGroupBy.NONE);
        assertThat(filter.search()).isEmpty();
    }

    @Test
    void defaultsToNoGroupingWithTheCompactConstructor() {
        StockMovementFilter filter = new StockMovementFilter(null, null, null,
                null, 0, 20);

        assertThat(filter.groupBy()).isEqualTo(StockMovementGroupBy.NONE);
        assertThat(filter.search()).isEmpty();
    }

    @Test
    void acceptsTheLargestAllowedPageSize() {
        StockMovementFilter filter = new StockMovementFilter(null, null, null,
                null, "APP", 0, 100, StockMovementGroupBy.NONE);

        assertThat(filter.size()).isEqualTo(100);
    }

    @ParameterizedTest
    @CsvSource({"-1,20", "0,0", "0,-1", "0,101"})
    void rejectsInvalidPagination(int page, int size) {
        assertThatThrownBy(() -> new StockMovementFilter(null, null, null,
                null, null, page, size, StockMovementGroupBy.NONE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsOversizedSearch() {
        assertThatThrownBy(() -> new StockMovementFilter(null, null, null,
                null, "a".repeat(201), 0, 20, StockMovementGroupBy.NONE))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

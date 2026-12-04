package com.cashly.cashly_api.catalog.products.domain.entity;

import com.cashly.cashly_api.catalog.products.domain.valueobjects.LotType;
import com.cashly.cashly_api.shared.domain.valueobjects.UnitOfMeasure;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Product lot selling")
class ProductLotTest {

    @Test
    void sells_units_by_lot_with_type_and_size() {
        Product product = Product.create("PRD-1", "Tornillo", null,
                UUID.randomUUID(), false, UnitOfMeasure.UNIT, true,
                LotType.BOX, 5, new BigDecimal("1"), BigDecimal.ZERO);

        assertThat(product.isSellByLot()).isTrue();
        assertThat(product.getLotType()).isEqualTo(LotType.BOX);
        assertThat(product.getUnitsPerLot()).isEqualTo(5);
    }

    @Test
    void rejects_lots_for_measurement_units() {
        assertThatThrownBy(() -> Product.create("PRD-2", "Harina", null,
                UUID.randomUUID(), false, UnitOfMeasure.KG, true, LotType.SACK,
                25, new BigDecimal("1"), BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("measured in units");
    }

    @Test
    void requires_positive_units_per_lot() {
        assertThatThrownBy(() -> Product.create("PRD-3", "Tornillo", null,
                UUID.randomUUID(), false, UnitOfMeasure.UNIT, true,
                LotType.BOX, 0, new BigDecimal("1"), BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("greater than zero");
    }

    @Test
    void clears_lot_configuration_when_disabled() {
        Product product = Product.create("PRD-4", "Tornillo", null,
                UUID.randomUUID(), false, UnitOfMeasure.UNIT, true,
                LotType.BOX, 5, new BigDecimal("1"), BigDecimal.ZERO);

        product.updateLot(false, null, null);

        assertThat(product.isSellByLot()).isFalse();
        assertThat(product.getLotType()).isNull();
        assertThat(product.getUnitsPerLot()).isNull();
    }
}

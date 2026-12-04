package com.cashly.cashly_api.shared.domain.valueobjects;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("UnitOfMeasure")
class UnitOfMeasureTest {

    @Test
    void only_unit_is_integer() {
        assertThat(UnitOfMeasure.UNIT.quantityScale()).isZero();
        assertThat(UnitOfMeasure.UNIT.allowsDecimals()).isFalse();

        assertThat(UnitOfMeasure.KG.quantityScale()).isEqualTo(3);
        assertThat(UnitOfMeasure.KG.allowsDecimals()).isTrue();
        assertThat(UnitOfMeasure.M2.allowsDecimals()).isTrue();
        assertThat(UnitOfMeasure.L.allowsDecimals()).isTrue();
    }

    @Test
    void parses_case_insensitively() {
        assertThat(UnitOfMeasure.from(" kg ")).isEqualTo(UnitOfMeasure.KG);
        assertThat(UnitOfMeasure.fromOrNull("m2")).isEqualTo(UnitOfMeasure.M2);
        assertThat(UnitOfMeasure.fromOrNull(null)).isNull();
    }

    @Test
    void rejects_unknown_units() {
        assertThatThrownBy(() -> UnitOfMeasure.from("BULTO"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown unit of measure");
    }
}

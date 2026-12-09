package com.cashly.cashly_api.shared.infrastructure.format;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;

import java.math.BigDecimal;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("QuantityFormatter Unit Tests")
class QuantityFormatterTest {

    @AfterEach
    void reset() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    @DisplayName("should render count units as whole numbers")
    void should_render_count_as_whole_number() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("es"));

        assertThat(QuantityFormatter.format(new BigDecimal("30.00"), "UNIT"))
                .isEqualTo("30 (u)");
        assertThat(QuantityFormatter.format(new BigDecimal("30.60"), "UNIT"))
                .isEqualTo("31 (u)");
    }

    @Test
    @DisplayName("should render other units with decimals and symbol")
    void should_render_other_units_with_decimals() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("es"));

        assertThat(QuantityFormatter.format(new BigDecimal("40"), "CM"))
                .isEqualTo("40 (cm)");
        assertThat(QuantityFormatter.format(new BigDecimal("40.5"), "CM"))
                .isEqualTo("40,5 (cm)");
        assertThat(QuantityFormatter.format(new BigDecimal("2.250"), "KG"))
                .isEqualTo("2,25 (kg)");
    }

    @Test
    @DisplayName("should keep plain number when no unit is provided")
    void should_keep_plain_number_without_unit() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("en"));

        assertThat(QuantityFormatter.format(new BigDecimal("12.50"), null))
                .isEqualTo("12.5");
        assertThat(QuantityFormatter.format(null, "UNIT")).isEmpty();
    }

    @Test
    @DisplayName("should hide unit symbol when units are disabled")
    void should_hide_unit_symbol_when_units_disabled() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("es"));

        assertThat(QuantityFormatter.format(new BigDecimal("40.5"), "CM",
                false)).isEqualTo("40,5");
        assertThat(QuantityFormatter.format(new BigDecimal("30.60"), "UNIT",
                false)).isEqualTo("30,6");
    }
}

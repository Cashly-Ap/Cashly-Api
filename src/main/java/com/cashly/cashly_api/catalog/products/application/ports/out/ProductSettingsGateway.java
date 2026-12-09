package com.cashly.cashly_api.catalog.products.application.ports.out;

import com.cashly.cashly_api.shared.domain.valueobjects.UnitOfMeasure;

public interface ProductSettingsGateway {
    boolean unitsEnabled();

    boolean isUnitEnabled(UnitOfMeasure unit);

    boolean sellByLotEnabled();
}

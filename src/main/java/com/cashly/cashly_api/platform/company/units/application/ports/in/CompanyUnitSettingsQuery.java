package com.cashly.cashly_api.platform.company.units.application.ports.in;

import com.cashly.cashly_api.shared.domain.valueobjects.UnitOfMeasure;
import com.cashly.cashly_api.platform.company.units.application.dto.response.CompanyUnitsResponse;
import com.cashly.cashly_api.platform.company.units.application.dto.response.UnitPresetResponse;

import java.util.List;
import java.util.Set;

public interface CompanyUnitSettingsQuery {
    CompanyUnitsResponse get();

    List<UnitPresetResponse> presets();

    Set<UnitOfMeasure> enabledUnits();

    boolean isEnabled(UnitOfMeasure unit);
}

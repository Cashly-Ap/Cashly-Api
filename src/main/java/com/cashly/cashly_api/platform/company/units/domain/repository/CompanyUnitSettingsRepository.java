package com.cashly.cashly_api.platform.company.units.domain.repository;

import com.cashly.cashly_api.platform.company.units.domain.entity.CompanyUnitSettings;

public interface CompanyUnitSettingsRepository {
    CompanyUnitSettings get();
    void save(CompanyUnitSettings settings);
}

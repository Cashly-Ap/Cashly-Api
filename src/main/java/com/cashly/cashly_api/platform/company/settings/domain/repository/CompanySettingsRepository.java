package com.cashly.cashly_api.platform.company.settings.domain.repository;

import com.cashly.cashly_api.platform.company.settings.domain.entity.CompanySettings;

public interface CompanySettingsRepository {
    CompanySettings get();
    void save(CompanySettings settings);
}

package com.cashly.cashly_api.platform.company.settings.application.ports.in;

import com.cashly.cashly_api.platform.company.settings.application.dto.response.CompanySettingsResponse;

public interface CompanySettingsQuery {
    CompanySettingsResponse get();

    boolean unitsEnabled();

    boolean sellByLotEnabled();
}

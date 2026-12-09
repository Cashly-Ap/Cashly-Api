package com.cashly.cashly_api.platform.company.settings.infrastructure.web;

import com.cashly.cashly_api.platform.company.settings.application.dto.response.CompanySettingsResponse;
import com.cashly.cashly_api.platform.company.settings.application.ports.in.CompanySettingsQuery;
import com.cashly.cashly_api.platform.company.settings.application.update.request.UpdateCompanySettingsRequest;
import com.cashly.cashly_api.platform.company.settings.application.update.use_case.UpdateCompanySettingsUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/company/settings")
public class CompanySettingsController {

    private final CompanySettingsQuery query;
    private final UpdateCompanySettingsUseCase updateUseCase;

    public CompanySettingsController(CompanySettingsQuery query,
            UpdateCompanySettingsUseCase updateUseCase) {
        this.query = query;
        this.updateUseCase = updateUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('COMPANY_VIEW')")
    public ResponseEntity<CompanySettingsResponse> get() {
        return ResponseEntity.ok(query.get());
    }

    @PutMapping
    @PreAuthorize("hasAuthority('COMPANY_EDIT')")
    public ResponseEntity<CompanySettingsResponse> update(
            @Valid @RequestBody UpdateCompanySettingsRequest request) {
        return ResponseEntity.ok(updateUseCase.execute(request));
    }
}

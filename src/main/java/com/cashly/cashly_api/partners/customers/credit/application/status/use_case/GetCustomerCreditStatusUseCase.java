package com.cashly.cashly_api.partners.customers.credit.application.status.use_case;

import com.cashly.cashly_api.partners.customers.credit.application.dto.response.CreditStatusResponse;
import com.cashly.cashly_api.partners.customers.credit.application.dto.response.CreditStatusSummaryResponse;
import com.cashly.cashly_api.partners.customers.credit.application.ports.out.CreditValidationGateway;
import jakarta.transaction.Transactional;

import java.util.UUID;

public class GetCustomerCreditStatusUseCase {

    private final CreditValidationGateway creditValidationGateway;

    public GetCustomerCreditStatusUseCase(
            CreditValidationGateway creditValidationGateway) {
        this.creditValidationGateway = creditValidationGateway;
    }

    @Transactional
    public CreditStatusResponse execute(UUID customerId) {
        return creditValidationGateway.getCreditStatus(customerId);
    }

    @Transactional
    public CreditStatusSummaryResponse executeSummary(UUID customerId) {
        CreditStatusResponse status = creditValidationGateway
                .getCreditStatus(customerId);
        return new CreditStatusSummaryResponse(status.customerId(),
                status.creditLimit(), status.customerBalance(),
                status.availableCredit(), status.hasOverdue(),
                status.canCreateCreditInvoice());
    }
}

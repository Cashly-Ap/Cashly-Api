package com.cashly.cashly_api.finance.treasury.payments.collection.application.create.use_case;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityEvent;

import com.cashly.cashly_api.platform.notifications.application.ports.in.ActivityNotificationRecorder;

import com.cashly.cashly_api.finance.treasury.payments.collection.application.ports.out.PaymentActorGateway;
import com.cashly.cashly_api.finance.treasury.payments.collection.application.ports.out.PaymentCustomerGateway;
import com.cashly.cashly_api.finance.treasury.payments.collection.application.create.request.CreatePaymentRequest;
import com.cashly.cashly_api.finance.treasury.payments.collection.application.dto.response.PaymentResponse;
import com.cashly.cashly_api.finance.treasury.payments.collection.application.mappers.PaymentMapper;
import com.cashly.cashly_api.finance.treasury.payments.collection.domain.entity.Payment;
import com.cashly.cashly_api.finance.treasury.payments.collection.domain.repository.PaymentRepository;
import com.cashly.cashly_api.finance.treasury.payments.collection.domain.valueobjects.PaymentNumber;
import com.cashly.cashly_api.finance.treasury.payments.collection.domain.valueobjects.PaymentStatus;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import com.cashly.cashly_api.platform.audit.application.ports.in.Audited;

public class CreatePaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final PaymentCustomerGateway customers;
    private final PaymentActorGateway actors;

    private final ActivityNotificationRecorder activityNotifications;

    public CreatePaymentUseCase(PaymentRepository paymentRepository,
            PaymentCustomerGateway customers, PaymentActorGateway actors,
            ActivityNotificationRecorder activityNotifications) {
        this.activityNotifications = activityNotifications != null
                ? activityNotifications
                : ActivityNotificationRecorder.NONE;
        this.paymentRepository = paymentRepository;
        this.customers = customers;
        this.actors = actors;
    }

    @Transactional
    @Audited(module = "finance", entityType = "PAYMENT", action = "CREATE")
    public PaymentResponse execute(CreatePaymentRequest request,
            UUID authenticatedUserId) {
        if (!customers.exists(request.customerId())) {
            throw new IllegalArgumentException(
                    "Customer not found: " + request.customerId());
        }

        UUID createdById = null;
        String createdByName = null;
        if (authenticatedUserId != null) {
            String userName = actors.findName(authenticatedUserId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "User not found: " + authenticatedUserId));
            createdById = authenticatedUserId;
            createdByName = userName;
        }

        PaymentStatus status = PaymentStatus.valueOf(request.status());
        validateRefund(request.customerId(), status, request.amount());

        int year = LocalDate.now().getYear();
        int sequence = paymentRepository.getNextSequenceForYear(year);
        PaymentNumber paymentNumber = PaymentNumber.of(year, sequence);

        Payment payment = Payment.create(paymentNumber, request.customerId(),
                request.amount(), request.paymentMethodId(),
                request.referenceNumber(), request.paymentDate(),
                request.notes(), createdById, createdByName, status);

        Payment saved = paymentRepository.save(payment);
        activityNotifications.record(ActivityEvent.of("FINANCE_TREASURY_RECEIVABLES",
                "PAY_WITH_VALIDATION", "PAYMENT",
                saved.getId().value(), saved.getPaymentNumber().value(),
                authenticatedUserId));
        return PaymentMapper.toResponse(saved);
    }

    private void validateRefund(UUID customerId, PaymentStatus status,
            BigDecimal amount) {
        if (status != PaymentStatus.REFUND) {
            return;
        }

        BigDecimal refundableAmount = paymentRepository
                .getRefundableAmountByCustomerId(customerId);
        if (refundableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Cannot create a refund because the customer has no applied payments");
        }
        if (amount.compareTo(refundableAmount) > 0) {
            throw new IllegalArgumentException(
                    "Refund amount cannot exceed customer's refundable balance");
        }
    }
}

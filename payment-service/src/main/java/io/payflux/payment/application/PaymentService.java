package io.payflux.payment.application;

import io.payflux.payment.application.command.CreatePaymentCommand;
import io.payflux.payment.application.exception.IdempotencyConflictException;
import io.payflux.payment.application.exception.PaymentNotFoundException;
import io.payflux.payment.application.policy.PaymentEligibility;
import io.payflux.payment.application.port.in.CreatePaymentUseCase;
import io.payflux.payment.application.port.in.GetPaymentUseCase;
import io.payflux.payment.application.port.in.StartPaymentValidationUseCase;
import io.payflux.payment.application.port.out.FundsReservation;
import io.payflux.payment.application.port.out.PaymentRepository;
import io.payflux.payment.application.port.out.model.*;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentFailureReason;
import io.payflux.payment.domain.PaymentId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public class PaymentService implements
        CreatePaymentUseCase,
        GetPaymentUseCase,
        StartPaymentValidationUseCase {

    private final PaymentRepository paymentRepository;
    private final PaymentEligibility paymentEligibility;
    private final FundsReservation fundsReservation;

    public PaymentService(PaymentRepository paymentRepository,
                          PaymentEligibility paymentEligibility,
                          FundsReservation fundsReservation) {
        this.paymentRepository = Objects.requireNonNull(paymentRepository, "Payment repository must not be null");
        this.paymentEligibility = Objects.requireNonNull(paymentEligibility, "Payment eligibility must not be null");
        this.fundsReservation = Objects.requireNonNull(fundsReservation, "Funds reservation must not be null");
    }

    @Override
    public Payment createPayment(CreatePaymentCommand command) {
        Objects.requireNonNull(command, "Create payment command must not be null");

        Payment payment = new Payment(
                PaymentId.generate(),
                command.sourceAccountId(),
                command.destinationAccountId(),
                new Money(command.amount(), command.currency()),
                command.idempotencyKey(),
                Instant.now()
        );

        Payment persistedPayment = paymentRepository.saveIfAbsent(payment);

        if (!samePaymentRequest(payment, persistedPayment)) {
            throw new IdempotencyConflictException(command.idempotencyKey());
        }

        return persistedPayment;
    }

    @Override
    public Optional<Payment> findById(PaymentId paymentId) {
        return paymentRepository.findById(paymentId);
    }

    private boolean samePaymentRequest(Payment requested, Payment existing) {
        return requested.sourceAccountId().equals(existing.sourceAccountId())
                && requested.destinationAccountId().equals(existing.destinationAccountId())
                && requested.money().equals(existing.money());
    }

    @Override
    public Payment startValidation(PaymentId paymentId) {
        Objects.requireNonNull(paymentId, "Payment id must not be null");

        VersionedPayment versionedPayment = paymentRepository
                .findWithVersionById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        Payment payment = versionedPayment.payment();

        payment.startValidation();

        VersionedPayment validatingPayment = paymentRepository.update(versionedPayment);

        PaymentEligibilityResult eligibilityResult = paymentEligibility.check(validatingPayment.payment());

        if (!eligibilityResult.eligible()) {
            PaymentFailureReason failureReason = toPaymentFailureReason(eligibilityResult.reason());

            validatingPayment
                    .payment()
                    .rejectValidation(failureReason);

            return paymentRepository
                    .update(validatingPayment)
                    .payment();
        }

        FundsReservationResult reservationResult = fundsReservation.reserve(validatingPayment.payment());

        if (!reservationResult.successful()) {
            PaymentFailureReason failureReason = mapReservationFailure(reservationResult.rejectionReason());

            validatingPayment
                    .payment()
                    .rejectValidation(failureReason);

            return paymentRepository
                    .update(validatingPayment)
                    .payment();
        }

        validatingPayment
                .payment()
                .markFundsReserved(reservationResult.reservationReference());

        return paymentRepository
                .update(validatingPayment)
                .payment();

    }

    private PaymentFailureReason toPaymentFailureReason(PaymentIneligibilityReason reason) {
        return switch (reason) {
            case SOURCE_ACCOUNT_NOT_FOUND -> PaymentFailureReason.SOURCE_ACCOUNT_NOT_FOUND;
            case SOURCE_ACCOUNT_INACTIVE -> PaymentFailureReason.SOURCE_ACCOUNT_INACTIVE;
            case DESTINATION_ACCOUNT_NOT_FOUND -> PaymentFailureReason.DESTINATION_ACCOUNT_NOT_FOUND;
            case DESTINATION_ACCOUNT_INACTIVE -> PaymentFailureReason.DESTINATION_ACCOUNT_INACTIVE;
            case CURRENCY_NOT_SUPPORTED -> PaymentFailureReason.CURRENCY_NOT_SUPPORTED;
        };
    }

    private PaymentFailureReason mapReservationFailure(FundsReservationRejectionReason reason) {
        return switch (reason) {
            case SOURCE_ACCOUNT_NOT_FOUND -> PaymentFailureReason.SOURCE_ACCOUNT_NOT_FOUND;

            case SOURCE_ACCOUNT_INACTIVE -> PaymentFailureReason.SOURCE_ACCOUNT_INACTIVE;

            case CURRENCY_NOT_SUPPORTED -> PaymentFailureReason.CURRENCY_NOT_SUPPORTED;

            case INSUFFICIENT_FUNDS -> PaymentFailureReason.INSUFFICIENT_FUNDS;
        };
    }

}
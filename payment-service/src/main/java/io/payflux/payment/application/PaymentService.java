package io.payflux.payment.application;

import io.payflux.payment.application.command.CreatePaymentCommand;
import io.payflux.payment.application.exception.IdempotencyConflictException;
import io.payflux.payment.application.exception.PaymentNotFoundException;
import io.payflux.payment.application.port.in.CreatePaymentUseCase;
import io.payflux.payment.application.port.in.GetPaymentUseCase;
import io.payflux.payment.application.port.in.StartPaymentValidationUseCase;
import io.payflux.payment.application.port.out.PaymentRepository;
import io.payflux.payment.application.port.out.model.VersionedPayment;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public class PaymentService implements
        CreatePaymentUseCase,
        GetPaymentUseCase,
        StartPaymentValidationUseCase {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = Objects.requireNonNull(paymentRepository, "Payment repository must not be null");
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
        return requested.sourceAccountId().equalsIgnoreCase(existing.sourceAccountId())
                && requested.destinationAccountId().equalsIgnoreCase(existing.destinationAccountId())
                && requested.money().equals(existing.money());
    }

    @Override
    public Payment startValidation(PaymentId paymentId) {
        Objects.requireNonNull(paymentId, "Payment id must not be null");

        VersionedPayment versionedPayment = paymentRepository
                .findWithVersionById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        versionedPayment.payment().startValidation();

        VersionedPayment updatedPayment = paymentRepository.update(versionedPayment);

        return updatedPayment.payment();
    }

}
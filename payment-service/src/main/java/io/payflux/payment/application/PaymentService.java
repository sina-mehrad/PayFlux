package io.payflux.payment.application;

import io.payflux.payment.application.command.CreatePaymentCommand;
import io.payflux.payment.application.port.in.CreatePaymentUseCase;
import io.payflux.payment.application.port.in.GetPaymentUseCase;
import io.payflux.payment.application.port.out.PaymentRepository;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public class PaymentService implements CreatePaymentUseCase, GetPaymentUseCase {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = Objects.requireNonNull(paymentRepository, "Payment repository must not be null");
    }

    @Override
    public Payment createPayment(CreatePaymentCommand command) {
        Payment payment = new Payment(
                PaymentId.generate(),
                command.sourceAccountId(),
                command.destinationAccountId(),
                new Money(command.amount(), command.currency()),
                command.idempotencyKey(),
                Instant.now()
        );

        return paymentRepository.save(payment);
    }

    @Override
    public Optional<Payment> findById(PaymentId paymentId) {
        return paymentRepository.findById(paymentId);
    }

}
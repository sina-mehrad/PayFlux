package io.payflux.payment.application;

import io.payflux.payment.application.port.out.PaymentRepository;
import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;

import java.time.Instant;
import java.util.Objects;

public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = Objects.requireNonNull(paymentRepository, "Payment repository must not be null");
    }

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

}
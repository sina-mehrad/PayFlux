package io.payflux.payment.application.port.out;

import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;

import java.util.Optional;

public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findById(PaymentId paymentId);

}
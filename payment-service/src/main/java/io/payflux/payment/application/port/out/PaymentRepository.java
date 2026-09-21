package io.payflux.payment.application.port.out;

import io.payflux.payment.domain.Payment;

public interface PaymentRepository {

    Payment save(Payment payment);

}
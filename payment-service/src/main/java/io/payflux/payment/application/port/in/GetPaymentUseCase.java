package io.payflux.payment.application.port.in;

import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;

import java.util.Optional;

public interface GetPaymentUseCase {

    Optional<Payment> findById(PaymentId paymentId);

}
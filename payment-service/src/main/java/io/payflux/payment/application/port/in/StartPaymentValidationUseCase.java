package io.payflux.payment.application.port.in;

import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;

public interface StartPaymentValidationUseCase {

    Payment startValidation(PaymentId paymentId);

}
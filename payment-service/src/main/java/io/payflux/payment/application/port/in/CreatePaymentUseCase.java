package io.payflux.payment.application.port.in;

import io.payflux.payment.application.command.CreatePaymentCommand;
import io.payflux.payment.domain.Payment;

public interface CreatePaymentUseCase {

    Payment createPayment(CreatePaymentCommand command);

}
package io.payflux.payment.application.port.out;

import io.payflux.payment.application.port.out.model.FundsReservationResult;
import io.payflux.payment.domain.Payment;

public interface FundsReservation {

    FundsReservationResult reserve(Payment payment);

}
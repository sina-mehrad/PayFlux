package io.payflux.account.application.port.out;

import io.payflux.account.application.port.out.model.FundsReservationClaim;
import io.payflux.account.domain.reservation.FundsReservation;

import java.util.Optional;

public interface FundsReservationRepository {

    FundsReservation save(FundsReservation reservation);

    FundsReservationClaim saveIfAbsent(FundsReservation reservation);

    Optional<FundsReservation> findByPaymentReference(String paymentReference);

}
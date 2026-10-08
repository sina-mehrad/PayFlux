package io.payflux.account.application.port.out.model;

import io.payflux.account.domain.reservation.FundsReservation;

import java.util.Objects;

public record FundsReservationClaim(FundsReservation reservation,
                                    boolean created) {

    public FundsReservationClaim {
        Objects.requireNonNull(reservation, "Funds reservation must not be null");
    }

    public static FundsReservationClaim created(FundsReservation reservation) {
        return new FundsReservationClaim(reservation, true);
    }

    public static FundsReservationClaim existing(FundsReservation reservation) {
        return new FundsReservationClaim(reservation, false);
    }

}
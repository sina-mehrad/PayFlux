package io.payflux.account.domain.reservation;

import java.util.Objects;
import java.util.UUID;

public record FundsReservationId(UUID value) {

    public FundsReservationId {
        Objects.requireNonNull(value, "Funds reservation id must not be null");
    }

    public static FundsReservationId generate() {
        return new FundsReservationId(UUID.randomUUID());
    }

}
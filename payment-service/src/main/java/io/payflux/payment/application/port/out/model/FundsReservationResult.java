package io.payflux.payment.application.port.out.model;

import java.util.Objects;

public record FundsReservationResult(boolean successful,
                                     String reservationReference,
                                     FundsReservationRejectionReason rejectionReason) {

    public FundsReservationResult {
        if (successful) {
            if (reservationReference == null || reservationReference.isBlank()) {
                throw new IllegalArgumentException("Successful reservation must have a reservation reference");
            }

            if (rejectionReason != null) {
                throw new IllegalArgumentException("Successful reservation must not have a rejection reason");
            }
        } else {
            Objects.requireNonNull(rejectionReason, "Rejected reservation must have a rejection reason");

            if (reservationReference != null) {
                throw new IllegalArgumentException("Rejected reservation must not have a reservation reference");
            }
        }
    }

    public static FundsReservationResult success(String reservationReference) {
        return new FundsReservationResult(true, reservationReference, null);
    }

    public static FundsReservationResult rejected(FundsReservationRejectionReason reason) {
        return new FundsReservationResult(false, null, reason);
    }

}
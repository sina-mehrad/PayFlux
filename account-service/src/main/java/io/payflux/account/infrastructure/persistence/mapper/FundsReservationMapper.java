package io.payflux.account.infrastructure.persistence.mapper;

import io.payflux.account.domain.AccountId;
import io.payflux.account.domain.reservation.FundsReservation;
import io.payflux.account.domain.reservation.FundsReservationId;
import io.payflux.account.infrastructure.persistence.entity.FundsReservationEntity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class FundsReservationMapper {

    public FundsReservationEntity toEntity(FundsReservation reservation) {
        Objects.requireNonNull(reservation, "Funds reservation must not be null");

        return new FundsReservationEntity(
                reservation.id().value(),
                reservation.accountId().value(),
                reservation.paymentReference(),
                reservation.currency(),
                reservation.amount(),
                reservation.status()
        );
    }

    public FundsReservation toDomain(FundsReservationEntity entity) {
        Objects.requireNonNull(entity, "Funds reservation entity must not be null");

        return FundsReservation.rehydrate(
                new FundsReservationId(entity.getId()),
                new AccountId(entity.getAccountId()),
                entity.getPaymentReference(),
                entity.getCurrency(),
                entity.getAmount(),
                entity.getStatus()
        );
    }

}
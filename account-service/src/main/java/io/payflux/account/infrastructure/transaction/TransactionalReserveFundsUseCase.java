package io.payflux.account.infrastructure.transaction;

import io.payflux.account.application.command.ReserveFundsCommand;
import io.payflux.account.application.port.in.ReserveFundsUseCase;
import io.payflux.account.domain.reservation.FundsReservation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

public class TransactionalReserveFundsUseCase implements ReserveFundsUseCase {

    private final ReserveFundsUseCase delegate;

    public TransactionalReserveFundsUseCase(ReserveFundsUseCase delegate) {
        this.delegate = Objects.requireNonNull(delegate, "Reserve funds delegate must not be null");
    }

    @Override
    @Transactional
    public FundsReservation reserve(ReserveFundsCommand command) {
        return delegate.reserve(command);
    }

}
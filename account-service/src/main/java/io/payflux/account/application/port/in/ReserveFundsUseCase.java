package io.payflux.account.application.port.in;

import io.payflux.account.application.command.ReserveFundsCommand;
import io.payflux.account.domain.reservation.FundsReservation;

public interface ReserveFundsUseCase {

    FundsReservation reserve(ReserveFundsCommand command);

}
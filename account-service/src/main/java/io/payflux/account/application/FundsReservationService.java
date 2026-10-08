package io.payflux.account.application;

import io.payflux.account.application.command.ReserveFundsCommand;
import io.payflux.account.application.exception.AccountNotFoundException;
import io.payflux.account.application.exception.FundsReservationConflictException;
import io.payflux.account.application.port.in.ReserveFundsUseCase;
import io.payflux.account.application.port.out.AccountRepository;
import io.payflux.account.application.port.out.FundsReservationRepository;
import io.payflux.account.application.port.out.model.FundsReservationClaim;
import io.payflux.account.domain.Account;
import io.payflux.account.domain.reservation.FundsReservation;
import io.payflux.account.domain.reservation.FundsReservationId;

import java.util.Objects;

public class FundsReservationService implements ReserveFundsUseCase {

    private final AccountRepository accountRepository;
    private final FundsReservationRepository fundsReservationRepository;

    public FundsReservationService(AccountRepository accountRepository,
                                   FundsReservationRepository fundsReservationRepository) {
        this.accountRepository = Objects
                .requireNonNull(accountRepository, "Account repository must not be null");
        this.fundsReservationRepository = Objects
                .requireNonNull(fundsReservationRepository, "Funds reservation repository must not be null");
    }

    @Override
    public FundsReservation reserve(ReserveFundsCommand command) {
        Objects.requireNonNull(command, "Reserve funds command must not be null");

        FundsReservation reservation = new FundsReservation(
                FundsReservationId.generate(),
                command.accountId(),
                command.paymentReference(),
                command.currency(),
                command.amount());

        FundsReservationClaim claim = fundsReservationRepository.saveIfAbsent(reservation);

        if (!claim.created()) {
            FundsReservation existingReservation = claim.reservation();

            if (!sameReservationRequest(command, existingReservation)) {
                throw new FundsReservationConflictException(command.paymentReference());
            }

            return existingReservation;
        }

        Account account = accountRepository
                .findByIdForUpdate(command.accountId())
                .orElseThrow(() -> new AccountNotFoundException(command.accountId()));

        account.reserveFunds(command.currency(), command.amount());

        accountRepository.save(account);

        return reservation;
    }

    private boolean sameReservationRequest(ReserveFundsCommand command, FundsReservation reservation) {
        return command.accountId().equals(reservation.accountId())
                && command.currency() == reservation.currency()
                && command.amount().compareTo(reservation.amount()) == 0;
    }

}
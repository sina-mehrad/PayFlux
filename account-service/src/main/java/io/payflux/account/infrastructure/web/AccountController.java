package io.payflux.account.infrastructure.web;

import io.payflux.account.application.command.ReserveFundsCommand;
import io.payflux.account.application.port.in.GetAccountUseCase;
import io.payflux.account.application.port.in.ReserveFundsUseCase;
import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountId;
import io.payflux.account.domain.reservation.FundsReservation;
import io.payflux.account.infrastructure.web.request.ReserveFundsRequest;
import io.payflux.account.infrastructure.web.response.AccountResponse;
import io.payflux.account.infrastructure.web.response.FundsReservationResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final GetAccountUseCase getAccountUseCase;
    private final ReserveFundsUseCase reserveFundsUseCase;

    public AccountController(GetAccountUseCase getAccountUseCase, ReserveFundsUseCase reserveFundsUseCase) {
        this.getAccountUseCase = Objects.
                requireNonNull(getAccountUseCase, "Get account use case must not be null");
        this.reserveFundsUseCase = Objects
                .requireNonNull(reserveFundsUseCase, "Reserve funds use case must not be null");
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String id) {
        return getAccountUseCase
                .findById(new AccountId(id))
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{accountId}/reservations")
    public ResponseEntity<FundsReservationResponse> reserveFunds(@PathVariable String accountId,
                                                                 @Valid @RequestBody ReserveFundsRequest request) {
        FundsReservation reservation = reserveFundsUseCase.reserve(new ReserveFundsCommand(
                new AccountId(accountId),
                request.paymentReference(),
                request.currency(),
                request.amount()
        ));

        return ResponseEntity.
                ok(new FundsReservationResponse(
                        reservation.id().value(),
                        reservation.accountId().value(),
                        reservation.paymentReference(),
                        reservation.currency(),
                        reservation.amount(),
                        reservation.status()));
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.id().value(),
                account.status(),
                Set.copyOf(account.balances().keySet())
        );
    }

}
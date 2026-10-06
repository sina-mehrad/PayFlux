package io.payflux.account.infrastructure.web;

import io.payflux.account.application.port.in.GetAccountUseCase;
import io.payflux.account.domain.Account;
import io.payflux.account.domain.AccountId;
import io.payflux.account.infrastructure.web.response.AccountResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final GetAccountUseCase getAccountUseCase;

    public AccountController(GetAccountUseCase getAccountUseCase) {
        this.getAccountUseCase = Objects.requireNonNull(getAccountUseCase, "Get account use case must not be null");
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String id) {
        return getAccountUseCase
                .findById(new AccountId(id))
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.id().value(),
                account.status(),
                account.supportedCurrencies()
        );
    }

}
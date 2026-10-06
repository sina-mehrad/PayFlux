package io.payflux.payment.application.port.out;

import io.payflux.payment.application.port.out.model.AccountDetails;

import java.util.Optional;

public interface AccountQuery {

    Optional<AccountDetails> findById(String accountId);

}
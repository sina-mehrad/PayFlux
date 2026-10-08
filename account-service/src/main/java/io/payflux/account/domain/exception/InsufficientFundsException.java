package io.payflux.account.domain.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(BigDecimal availableAmount, BigDecimal requestedAmount) {
        super("Insufficient funds: available=" + availableAmount + ", requested=" + requestedAmount);
    }

}
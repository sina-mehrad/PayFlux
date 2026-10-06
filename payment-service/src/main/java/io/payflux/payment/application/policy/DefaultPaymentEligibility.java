package io.payflux.payment.application.policy;

import io.payflux.payment.application.port.out.AccountQuery;
import io.payflux.payment.application.port.out.model.AccountDetails;
import io.payflux.payment.application.port.out.model.AccountStatus;
import io.payflux.payment.application.port.out.model.PaymentEligibilityResult;
import io.payflux.payment.application.port.out.model.PaymentIneligibilityReason;
import io.payflux.payment.domain.Payment;

import java.util.Objects;

public class DefaultPaymentEligibility implements PaymentEligibility {

    private final AccountQuery accountQuery;

    public DefaultPaymentEligibility(AccountQuery accountQuery) {
        this.accountQuery = Objects.requireNonNull(accountQuery, "Account query must not be null");
    }

    @Override
    public PaymentEligibilityResult check(Payment payment) {
        Objects.requireNonNull(payment, "Payment must not be null");

        AccountDetails sourceAccount = accountQuery
                .findById(payment.sourceAccountId())
                .orElse(null);

        if (sourceAccount == null) {
            return PaymentEligibilityResult.rejected(PaymentIneligibilityReason.SOURCE_ACCOUNT_NOT_FOUND);
        }

        if (sourceAccount.status() != AccountStatus.ACTIVE) {
            return PaymentEligibilityResult.rejected(PaymentIneligibilityReason.SOURCE_ACCOUNT_INACTIVE);
        }

        AccountDetails destinationAccount = accountQuery
                .findById(payment.destinationAccountId())
                .orElse(null);

        if (destinationAccount == null) {
            return PaymentEligibilityResult.rejected(PaymentIneligibilityReason.DESTINATION_ACCOUNT_NOT_FOUND);
        }

        if (destinationAccount.status() != AccountStatus.ACTIVE) {
            return PaymentEligibilityResult.rejected(PaymentIneligibilityReason.DESTINATION_ACCOUNT_INACTIVE);
        }

        if (!sourceAccount.supportedCurrencies().contains(payment.money().currency())
                || !destinationAccount.supportedCurrencies().contains(payment.money().currency())) {

            return PaymentEligibilityResult.rejected(PaymentIneligibilityReason.CURRENCY_NOT_SUPPORTED);
        }

        return PaymentEligibilityResult.allowed();
    }

}
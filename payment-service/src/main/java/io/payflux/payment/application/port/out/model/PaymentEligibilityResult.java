package io.payflux.payment.application.port.out.model;

import java.util.Objects;

public record PaymentEligibilityResult(boolean eligible,
                                       PaymentIneligibilityReason reason) {

    public PaymentEligibilityResult {
        if (eligible && reason != null) {
            throw new IllegalArgumentException("Eligible payment must not have an ineligibility reason");
        }

        if (!eligible) {
            Objects.requireNonNull(reason, "Ineligible payment must have a reason");
        }

    }

    public static PaymentEligibilityResult allowed() {
        return new PaymentEligibilityResult(true, null);
    }

    public static PaymentEligibilityResult rejected(PaymentIneligibilityReason reason) {
        return new PaymentEligibilityResult(false, reason);
    }

}
package io.payflux.payment.application.policy;

import io.payflux.payment.application.port.out.model.PaymentEligibilityResult;
import io.payflux.payment.domain.Payment;

public interface PaymentEligibility {

    PaymentEligibilityResult check(Payment payment);

}
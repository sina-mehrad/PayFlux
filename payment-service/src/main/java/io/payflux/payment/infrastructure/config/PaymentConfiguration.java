package io.payflux.payment.infrastructure.config;

import io.payflux.payment.application.PaymentService;
import io.payflux.payment.application.policy.DefaultPaymentEligibility;
import io.payflux.payment.application.policy.PaymentEligibility;
import io.payflux.payment.application.port.out.AccountQuery;
import io.payflux.payment.application.port.out.PaymentRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentConfiguration {

    @Bean
    PaymentService paymentService(PaymentRepository paymentRepository, PaymentEligibility paymentEligibility) {
        return new PaymentService(paymentRepository, paymentEligibility);
    }

    @Bean
    public PaymentEligibility paymentEligibility(AccountQuery accountQuery) {
        return new DefaultPaymentEligibility(accountQuery);
    }

}
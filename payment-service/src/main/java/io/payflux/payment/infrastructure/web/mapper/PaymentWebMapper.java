package io.payflux.payment.infrastructure.web.mapper;

import io.payflux.payment.application.command.CreatePaymentCommand;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.infrastructure.web.request.CreatePaymentRequest;
import io.payflux.payment.infrastructure.web.response.PaymentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PaymentWebMapper {

    CreatePaymentCommand toCommand(CreatePaymentRequest request);

    @Mapping(target = "id", expression = "java(payment.id().value())")
    @Mapping(target = "sourceAccountId", expression = "java(payment.sourceAccountId())")
    @Mapping(target = "destinationAccountId", expression = "java(payment.destinationAccountId())")
    @Mapping(target = "amount", expression = "java(payment.money().amount())")
    @Mapping(target = "currency", expression = "java(payment.money().currency())")
    @Mapping(target = "idempotencyKey", expression = "java(payment.idempotencyKey())")
    @Mapping(target = "status", expression = "java(payment.status())")
    @Mapping(target = "failureReason", expression = "java(payment.failureReason())")
    @Mapping(target = "createdAt", expression = "java(payment.createdAt())")
    @Mapping(target = "fundsReservationReference", expression = "java(payment.fundsReservationReference())")
    PaymentResponse toResponse(Payment payment);

}
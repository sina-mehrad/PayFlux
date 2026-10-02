package io.payflux.payment.infrastructure.persistence.mapper;

import io.payflux.payment.domain.Money;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
import io.payflux.payment.infrastructure.persistence.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.Objects;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface PaymentMapper {

    @Mapping(target = "id", expression = "java(payment.id().value())")
    @Mapping(target = "sourceAccountId", expression = "java(payment.sourceAccountId())")
    @Mapping(target = "destinationAccountId", expression = "java(payment.destinationAccountId())")
    @Mapping(target = "amount", expression = "java(payment.money().amount())")
    @Mapping(target = "currency", expression = "java(payment.money().currency())")
    @Mapping(target = "idempotencyKey", expression = "java(payment.idempotencyKey())")
    @Mapping(target = "createdAt", expression = "java(payment.createdAt())")
    @Mapping(target = "status", expression = "java(payment.status())")
    PaymentEntity toEntity(Payment payment);

    default Payment toDomain(PaymentEntity entity) {
        Objects.requireNonNull(entity, "Payment entity must not be null");

        return Payment.rehydrate(
                new PaymentId(entity.getId()),
                entity.getSourceAccountId(),
                entity.getDestinationAccountId(),
                new Money(entity.getAmount(), entity.getCurrency()),
                entity.getIdempotencyKey(),
                entity.getCreatedAt(),
                entity.getStatus()
        );
    }

}
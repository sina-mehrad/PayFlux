package io.payflux.payment.infrastructure.web;

import io.payflux.payment.application.command.CreatePaymentCommand;
import io.payflux.payment.application.port.in.CreatePaymentUseCase;
import io.payflux.payment.application.port.in.GetPaymentUseCase;
import io.payflux.payment.application.port.in.StartPaymentValidationUseCase;
import io.payflux.payment.domain.Payment;
import io.payflux.payment.domain.PaymentId;
import io.payflux.payment.infrastructure.web.mapper.PaymentWebMapper;
import io.payflux.payment.infrastructure.web.request.CreatePaymentRequest;
import io.payflux.payment.infrastructure.web.response.PaymentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final CreatePaymentUseCase createPaymentUseCase;
    private final GetPaymentUseCase getPaymentUseCase;
    private final StartPaymentValidationUseCase startPaymentValidationUseCase;
    private final PaymentWebMapper paymentWebMapper;

    public PaymentController(CreatePaymentUseCase createPaymentUseCase,
                             GetPaymentUseCase getPaymentUseCase,
                             StartPaymentValidationUseCase startPaymentValidationUseCase,
                             PaymentWebMapper paymentWebMapper) {
        this.createPaymentUseCase = createPaymentUseCase;
        this.getPaymentUseCase = getPaymentUseCase;
        this.startPaymentValidationUseCase = startPaymentValidationUseCase;
        this.paymentWebMapper = paymentWebMapper;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        CreatePaymentCommand command = paymentWebMapper.toCommand(request);

        Payment payment = createPaymentUseCase.createPayment(command);

        PaymentResponse response = paymentWebMapper.toResponse(payment);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID id) {
        return getPaymentUseCase
                .findById(new PaymentId(id))
                .map(paymentWebMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/validation")
    public ResponseEntity<PaymentResponse> startValidation(@PathVariable UUID id) {
        Payment payment = startPaymentValidationUseCase.startValidation(new PaymentId(id));

        return ResponseEntity.ok(paymentWebMapper.toResponse(payment));
    }

}
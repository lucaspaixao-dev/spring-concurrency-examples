package io.github.lucaspaixaodev.springconcurrencyexamples.payment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/payments")
public class PaymentEndpoint {

    private final PaymentService paymentService;

    public PaymentEndpoint(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<Payment> pay(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody PaymentRequest request
    ) {
        Payment payment = paymentService.pay(idempotencyKey, request.amount());
        return ResponseEntity.ok(payment);
    }

    public record PaymentRequest(BigDecimal amount) {
    }
}

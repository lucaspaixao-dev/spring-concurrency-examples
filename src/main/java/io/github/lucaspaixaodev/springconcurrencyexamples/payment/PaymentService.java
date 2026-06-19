package io.github.lucaspaixaodev.springconcurrencyexamples.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository repository;

    @Autowired
    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Payment pay(String idempotencyKey, BigDecimal amount) {
        int created = repository.insertIfAbsent(
                UUID.randomUUID().toString(),
                amount,
                idempotencyKey
        );

        if (created == 0) {
            Payment existsPayment = repository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> new IllegalStateException("Payment not found after insertIfAbsent"));

            return switch (existsPayment.getStatus()) {
                case COMPLETED, FAILED -> existsPayment;
                case PROCESSING -> throw new PaymentInProgressException();
            };
        }

        // insert succeeded: a brand new payment was created with PROCESSING status
        Payment payment = repository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Payment not found after insert"));

        // call the gateway to process the charge
        // gateway.charge(idempotencyKey, amount);

        // mark the transaction as completed and return the payment
        payment.setStatus(PaymentStatus.COMPLETED);
        return repository.save(payment);
    }
}

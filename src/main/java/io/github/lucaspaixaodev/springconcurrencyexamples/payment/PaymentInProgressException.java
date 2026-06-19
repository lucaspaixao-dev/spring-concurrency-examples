package io.github.lucaspaixaodev.springconcurrencyexamples.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // 409
public class PaymentInProgressException extends RuntimeException {

    public PaymentInProgressException() {
        super("Payment already in progress for this idempotency key");
    }
}

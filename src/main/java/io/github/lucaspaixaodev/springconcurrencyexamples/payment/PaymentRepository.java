package io.github.lucaspaixaodev.springconcurrencyexamples.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    @Modifying
    @Query(
            value = """
                        INSERT INTO payments (id, amount, idempotency_key, status)
                        VALUES (:id, :amount, :idempotencyKey, 'PROCESSING')
                        ON CONFLICT (idempotency_key) DO NOTHING
                    """,
            nativeQuery = true
    )
    int insertIfAbsent(
            String id,
            BigDecimal amount,
            String idempotencyKey
    );

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
}

package io.github.lucaspaixaodev.springconcurrencyexamples.wallet;

import jakarta.persistence.LockModeType;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.id = :id")
    @NullMarked
    Optional<Wallet> findById(UUID id);
}

/*
BEGIN;

-- Locks the wallet row. Any other transaction that tries to run
-- FOR UPDATE on this SAME row blocks here until the COMMIT.

SELECT id, balance
FROM wallets
WHERE id = 123
FOR UPDATE;

-- The application checks in memory: balance >= 100?
-- If so, it debits:

UPDATE wallets
SET balance = balance - 100
WHERE id = 123;

COMMIT;  -- lock released here
 */
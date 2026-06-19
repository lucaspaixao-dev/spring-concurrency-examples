package io.github.lucaspaixaodev.springconcurrencyexamples.wallet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Illustrates two transactions trying to withdraw from the SAME wallet at the same time.
 * <p>
 * The wallet starts with a balance of 100 and two threads try to withdraw 100 each,
 * fired simultaneously. Thanks to the pessimistic lock (PESSIMISTIC_WRITE ->
 * SELECT ... FOR UPDATE) in {@link WalletRepository#findById(UUID)}, the database
 * serializes the two transactions on the SAME row:
 * <ul>
 *     <li>one transaction locks the row, reads 100, debits and commits (balance = 0);</li>
 *     <li>the other one blocks on the SELECT FOR UPDATE until the first commits,
 *     then reads 0 and the validation rejects the withdrawal.</li>
 * </ul>
 * Result: exactly 1 successful withdrawal, 1 rejected, and no negative balance
 * (no lost update / overdraft).
 */
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Testcontainers
class WalletConcurrencyTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletRepository walletRepository;

    private UUID walletId;

    @BeforeEach
    void seedWallet() {
        walletRepository.deleteAll();
        Wallet wallet = new Wallet();
        wallet.setBalance(new BigDecimal("100.00"));
        walletId = walletRepository.save(wallet).getId();
    }

    @Test
    void twoSimultaneousWithdrawalsShouldSerialize() throws InterruptedException {
        int concurrentThreads = 2;
        BigDecimal withdrawAmount = new BigDecimal("100.00");

        CountDownLatch ready = new CountDownLatch(concurrentThreads); // all threads ready
        CountDownLatch start = new CountDownLatch(1);                 // single starting gun
        CountDownLatch done = new CountDownLatch(concurrentThreads);  // all threads finished

        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();

        try (ExecutorService pool = Executors.newFixedThreadPool(concurrentThreads)) {
            for (int i = 0; i < concurrentThreads; i++) {
                pool.submit(() -> {
                    ready.countDown();
                    try {
                        start.await(); // make sure both threads start together
                        walletService.withdraw(walletId, withdrawAmount);
                        successes.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (RuntimeException e) {
                        // insufficient / zero balance: the concurrent withdrawal was rejected
                        failures.incrementAndGet();
                    } finally {
                        done.countDown();
                    }
                });
            }

            ready.await();      // wait for both threads to reach the gate
            start.countDown();  // release both at the same time
            assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        }

        // Only one of the two withdrawals of 100 can succeed against a balance of 100.
        assertThat(successes.get()).isEqualTo(1);
        assertThat(failures.get()).isEqualTo(1);

        // And the final balance is never negative: it ended up exactly at 0.
        // (read via findAll to avoid going through findById with PESSIMISTIC_WRITE,
        //  which requires a read-write transaction for the SELECT ... FOR UPDATE)
        BigDecimal finalBalance = walletRepository.findAll().getFirst().getBalance();
        assertThat(finalBalance).isEqualByComparingTo(BigDecimal.ZERO);
    }
}

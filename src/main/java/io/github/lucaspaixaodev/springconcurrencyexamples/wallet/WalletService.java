package io.github.lucaspaixaodev.springconcurrencyexamples.wallet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    @Autowired
    public WalletService(WalletRepository repository) {
        this.walletRepository = repository;
    }

    @Transactional
    public void withdraw(UUID id, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        validateWithdrawal(wallet, amount);

        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);
    }

    private void validateWithdrawal(Wallet wallet, BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Withdrawal amount cannot be null");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }

        if (wallet.getBalance() == null) {
            throw new IllegalArgumentException("Wallet balance is not defined");
        }

        if (wallet.getBalance().compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Zero balance: withdrawal is not possible");
        }

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance for the withdrawal");
        }
    }
}

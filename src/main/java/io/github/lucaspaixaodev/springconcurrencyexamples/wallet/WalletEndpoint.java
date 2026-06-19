package io.github.lucaspaixaodev.springconcurrencyexamples.wallet;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/wallets")
public class WalletEndpoint {

    private final WalletService walletService;

    public WalletEndpoint(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Void> withdraw(@PathVariable UUID id, @RequestBody WithdrawRequest request) {
        walletService.withdraw(id, request.amount());
        return ResponseEntity.noContent().build();
    }

    public record WithdrawRequest(BigDecimal amount) {
    }
}
package org.example.game.walletservice.exception;

import lombok.Getter;

import java.util.UUID;

@Getter
public class WalletNotFoundException extends RuntimeException {
    private final UUID walletId;

    public WalletNotFoundException(String message) {
        super(message);
        this.walletId = null;
    }

    public WalletNotFoundException(UUID walletId) {
        super("Wallet not found: " + walletId);
        this.walletId = walletId;
    }
}

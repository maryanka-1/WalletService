package org.example.game.walletservice.exception;

import lombok.Getter;

@Getter
public class NotEnoughFundsException extends RuntimeException {
    private final Double balance;
    private final Double amount;

    public NotEnoughFundsException(String message) {
        super(message);
        this.balance = null;
        this.amount = null;
    }

    public NotEnoughFundsException(Double balance, Double amount) {
        super(String.format("Not enough funds. Balance %.2f, Amount %.2f", balance, amount));
        this.balance = balance;
        this.amount = amount;
    }
}

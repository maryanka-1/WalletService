package org.example.game.walletservice.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestOperation {
    @NotNull(message="Wallet ID can`t be null")
    private UUID walletId;

    @NotNull(message = "Operation type can`t be null")
    private OperationType type;

    @NotNull(message = "Amount can`t be null")
    @DecimalMin(value = "0.01", message = "Amount must be greater that 0.00")
    private double amount;
}

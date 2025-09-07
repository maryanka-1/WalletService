package org.example.game.walletservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name="wallets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Wallets {
    @Id
    private UUID id;

    @Column(nullable = false)
    private double balance = 0.0;
}

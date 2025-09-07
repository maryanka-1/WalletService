package org.example.game.walletservice.repository;

import org.example.game.walletservice.model.Wallets;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface WalletRepository extends JpaRepository<Wallets, UUID> {

    @Modifying
    @Query("update Wallets w set w.balance = w.balance + :amount " +
            "where w.id = :id and (w.balance >= :withdrawalCheck or :withdrawalCheck<=0)")
    int updateBalance(@Param("id") UUID id,
                      @Param("amount") Double amount,
                      @Param("withdrawalCheck") Double withdrawalCheck);

    @Query("select w.balance from Wallets w where w.id = :id")
    Double findBalanceById(@Param("id") UUID id);

    boolean existsById(UUID id);
}

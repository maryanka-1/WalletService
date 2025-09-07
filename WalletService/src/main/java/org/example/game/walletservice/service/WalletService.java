package org.example.game.walletservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.game.walletservice.exception.InvalidRequestException;
import org.example.game.walletservice.exception.NotEnoughFundsException;
import org.example.game.walletservice.exception.WalletNotFoundException;
import org.example.game.walletservice.model.OperationType;
import org.example.game.walletservice.model.RequestOperation;
import org.example.game.walletservice.model.Wallets;
import org.example.game.walletservice.repository.WalletRepository;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;

    @Transactional
    public Wallets createWallet(UUID walletId, Double initBalance) {
        if (initBalance < 0) {
            throw new InvalidRequestException("Init balance must be greater or equal zero");
        }
        Wallets wallet = new Wallets(walletId, initBalance);
        Wallets savedWallet = walletRepository.save(wallet);
        log.info("Wallet created: {}", savedWallet);
        return savedWallet;
    }

    public boolean walletExist(UUID walletId) {
        return walletRepository.existsById(walletId);
    }

    @Transactional(readOnly = true)
    public Double getBalance(UUID walletId) {
        Double balance = walletRepository.findBalanceById(walletId);
        if (balance == null) {
            throw new WalletNotFoundException("Wallet not found when trying to get the balance");
        }
        return balance;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @Retryable(exceptionExpression = "java.lang.Exception",
            maxAttempts = 5,
            backoff = @Backoff(delay = 100, multiplier = 2))
    public void makeOperation(RequestOperation operation) {
        log.debug("Making operation: {}", operation);

        Double amount;
        Double withdrawalCheck;
        if (operation.getType() == OperationType.DEPOSIT) {
            amount = operation.getAmount();
            withdrawalCheck = -1.0;
        } else {
            amount = -operation.getAmount();
            withdrawalCheck = operation.getAmount();
        }
        int updateRows = walletRepository.updateBalance(operation.getWalletId(), amount, withdrawalCheck);
        if (updateRows == 0) {
            handleFailUpdate(operation);
        }

        log.debug("Making operation: {} is successful", operation);
    }

    private void handleFailUpdate(RequestOperation operation) {
        boolean walletExist = walletRepository.existsById(operation.getWalletId());
        if (!walletExist) {
            log.warn("Wallet not found: {}", operation.getWalletId());
            throw new WalletNotFoundException(operation.getWalletId());
        } else if(operation.getType() == OperationType.WITHDRAW){
            Double balance = walletRepository.findBalanceById(operation.getWalletId());
            log.warn("Not enough funds on {}; balance {}, amount {}",
                    operation.getWalletId(),
                    balance,
                    operation.getAmount());
            throw new NotEnoughFundsException(balance, operation.getAmount());
        } else {
            log.warn("Failed making operation for wallet {}", operation.getWalletId());
            throw new InvalidRequestException("Failed making operation");
        }
    }


}

package org.example.game.walletservice.service;

import org.example.game.walletservice.exception.InvalidRequestException;
import org.example.game.walletservice.exception.NotEnoughFundsException;
import org.example.game.walletservice.exception.WalletNotFoundException;
import org.example.game.walletservice.model.OperationType;
import org.example.game.walletservice.model.RequestOperation;
import org.example.game.walletservice.model.Wallets;
import org.example.game.walletservice.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletService walletService;

    private UUID walletId;

    @BeforeEach
    void setUp() {
        walletId = UUID.randomUUID();
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreateWalletWithPositiveBalance() {
        Wallets wallet = new Wallets(walletId, 100.0);
        when(walletRepository.save(any(Wallets.class))).thenReturn(wallet);

        Wallets result = walletService.createWallet(walletId, 100.0);

        assertNotNull(result);
        assertEquals(walletId, result.getId());
        assertEquals(100.0, result.getBalance());
        verify(walletRepository).save(any(Wallets.class));
    }

    @Test
    void shouldCreateWalletWithNegativeBalance() {
        assertThrows(InvalidRequestException.class, () -> walletService.createWallet(walletId, -100.0));
        verify(walletRepository, never()).save(any(Wallets.class));
    }

    @Test
    void shouldWalletExistTrue() {
        when(walletRepository.existsById(walletId)).thenReturn(true);
        assertTrue(walletService.walletExist(walletId));
    }

    @Test
    void shouldWalletExistFalse() {
        when(walletRepository.existsById(walletId)).thenReturn(false);
        assertFalse(walletService.walletExist(walletId));
    }

    @Test
    void shouldGetBalance() {
        when(walletRepository.findBalanceById(walletId)).thenReturn(100.0);
        Double result = walletService.getBalance(walletId);
        assertEquals(100.0, result);
    }

    @Test
    void shouldGetExceptionWalletNotFound() {
        when(walletRepository.findBalanceById(walletId)).thenReturn(null);
        assertThrows(WalletNotFoundException.class, () -> {
            walletService.getBalance(walletId);
        });
    }

    @Test
    void shouldMakeOperationDeposit() {
        when(walletRepository.updateBalance(walletId, 100.0, -1.0)).thenReturn(1);
        RequestOperation operation = new RequestOperation(walletId, OperationType.DEPOSIT, 100.0);
        assertDoesNotThrow(() -> {
            walletService.makeOperation(operation);
        });
        verify(walletRepository).updateBalance(walletId, 100.0, -1.0);
    }

    @Test
    void shouldMakeOperationWithdraw() {
        when(walletRepository.updateBalance(walletId, -100.0, 100.0)).thenReturn(1);
        RequestOperation operation = new RequestOperation(walletId, OperationType.WITHDRAW, 100.0);
        assertDoesNotThrow(() -> {
            walletService.makeOperation(operation);
        });
        verify(walletRepository).updateBalance(walletId, -100.0, 100.0);
    }

    @Test
    void shouldGetExceptionNotEnoughFunds() {
        when(walletRepository.findBalanceById(walletId)).thenReturn(50.0);
        when(walletRepository.updateBalance(walletId, -100.0, 100.0)).thenReturn(0);
        when(walletRepository.existsById(walletId)).thenReturn(true);

        RequestOperation operation = new RequestOperation(walletId, OperationType.WITHDRAW, 100.0);
        NotEnoughFundsException exception = assertThrows(NotEnoughFundsException.class, () -> {
            walletService.makeOperation(operation);
        });
        assertEquals(50.0, exception.getBalance());
        assertEquals(100.0, exception.getAmount());
    }

    @Test
    void shouldTryMakeOperationAndGetExceptionWalletNotFound() {
        when(walletRepository.updateBalance(walletId, 100.0, -1.0)).thenReturn(0);
        when(walletRepository.existsById(walletId)).thenReturn(false);
        RequestOperation operation = new RequestOperation(walletId, OperationType.DEPOSIT, 100.0);

        WalletNotFoundException exception = assertThrows(WalletNotFoundException.class, () -> {
            walletService.makeOperation(operation);
        });
        assertEquals(walletId, exception.getWalletId());
    }

    @Test
    void shouldGetExceptionInvalidRequest(){
        when(walletRepository.updateBalance(walletId, 100.0, -1.0)).thenReturn(0);
        when(walletRepository.existsById(walletId)).thenReturn(true);
        RequestOperation operation = new RequestOperation(walletId, OperationType.DEPOSIT, 100.0);

        InvalidRequestException exception = assertThrows(InvalidRequestException.class, () -> {
            walletService.makeOperation(operation);
        });
        assertEquals("Failed making operation", exception.getMessage());
    }
}
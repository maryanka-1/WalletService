package org.example.game.walletservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.game.walletservice.model.OperationType;
import org.example.game.walletservice.model.RequestOperation;
import org.example.game.walletservice.model.Wallets;
import org.example.game.walletservice.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WalletController.class)
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WalletService walletService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID uuid;

    @TestConfiguration
    static class TestConf {
        @Bean
        public WalletService walletService() {
            return Mockito.mock(WalletService.class);
        }
    }

    @BeforeEach
    void setUp() {
        uuid = UUID.randomUUID();
        Mockito.reset(walletService);
    }

    @Test
    void shouldCreateWalletWithParam() throws Exception {
        Double initialBalance = 100.0;
        Wallets wallets = new Wallets(uuid, initialBalance);
        when(walletService.createWallet(any(UUID.class), any(Double.class))).thenReturn(wallets);
        mockMvc.perform(post("/api/v1/wallets/init")
                        .param("initBalance", initialBalance.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").exists());
        verify(walletService, times(1)).createWallet(any(UUID.class), eq(initialBalance));
    }

    @Test
    void shouldCreateWalletDefault() throws Exception {
        Wallets wallets = new Wallets(uuid, 0.0);
        when(walletService.createWallet(any(UUID.class), any(Double.class))).thenReturn(wallets);
        mockMvc.perform(post("/api/v1/wallets/init"))
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").exists());
        verify(walletService, times(1)).createWallet(any(UUID.class), eq(0.0));
    }

    @Test
    void shouldMakeOperationSuccessful() throws Exception {
        RequestOperation operation = new RequestOperation(uuid, OperationType.DEPOSIT, 100.0);
        doNothing().when(walletService).makeOperation(operation);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(operation)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").value("Operation successfully"));
        verify(walletService, times(1)).makeOperation(operation);
    }

    @Test
    void shouldGetWalletBalance() throws Exception {
        when(walletService.getBalance(uuid)).thenReturn(100.0);
        mockMvc.perform(get("/api/v1/wallets/{walletId}", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").value(100.0));
        verify(walletService, times(1)).getBalance(uuid);

    }
}
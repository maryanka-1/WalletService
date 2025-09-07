package org.example.game.walletservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.game.walletservice.model.ApiResponse;
import org.example.game.walletservice.model.RequestOperation;
import org.example.game.walletservice.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Slf4j
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService walletService;

    @PostMapping("/wallets/init")
    public ResponseEntity<ApiResponse<String>> createWallet(
            @RequestParam(defaultValue = "0.00") Double initBalance) {
        UUID uuid = UUID.randomUUID();
        log.info("Creating wallet {} with balance {}", uuid, initBalance);
        walletService.createWallet(uuid, initBalance);
        return ResponseEntity.ok(ApiResponse.success("Wallet " + uuid + "was created successfully"));

    }

    @PostMapping("/wallet")
    public ResponseEntity<ApiResponse<String>> makeOperation(
            @Valid @RequestBody RequestOperation operation) {
        log.info("Received operation request {}", operation);
        walletService.makeOperation(operation);
        return ResponseEntity.ok(ApiResponse.success("Operation successfully"));
    }

    @GetMapping("/wallets/{walletId}")
    public ResponseEntity<ApiResponse<Double>> getWalletBalance(@PathVariable UUID walletId) {
        log.info("Getting balance of wallet {}", walletId);
        Double balance = walletService.getBalance(walletId);
        return ResponseEntity.ok(ApiResponse.success(balance));
    }
}

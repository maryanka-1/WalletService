package org.example.game.walletservice.controller;

import org.example.game.walletservice.exception.InvalidRequestException;
import org.example.game.walletservice.exception.NotEnoughFundsException;
import org.example.game.walletservice.exception.WalletNotFoundException;
import org.example.game.walletservice.model.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {
    private GlobalExceptionHandler handler;
    private UUID uuid;

    @BeforeEach
    void setUp() {
        uuid = UUID.randomUUID();
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleWalletNotFound() {
        WalletNotFoundException exception = new WalletNotFoundException(uuid);
        ResponseEntity<ApiResponse<String>> response = handler.handleWalletNotFound(exception);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("error", response.getBody().getStatus());
        assertEquals("WALLET_NOT_FOUND", response.getBody().getCode());
        assertEquals("Wallet not found: "+uuid, response.getBody().getMessage());
    }

    @Test
    void shouldHandleNotEnoughFunds() {
        NotEnoughFundsException exception = new NotEnoughFundsException(1.0, 100.0);
        ResponseEntity<ApiResponse<String>> response = handler.handleNotEnoughFunds(exception);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", response.getBody().getStatus());
        assertEquals("NOT_ENOUGH_FUNDS", response.getBody().getCode());
        assertEquals("Not enough funds. Balance 1,00, Amount 100,00", response.getBody().getMessage());
    }

    @Test
    void shouldHandleInvalidRequest() {
        InvalidRequestException exception = new InvalidRequestException("Invalid request");
        ResponseEntity<ApiResponse<String>> response = handler.handleInvalidRequest(exception);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", response.getBody().getStatus());
        assertEquals("INVALID_REQUEST", response.getBody().getCode());
        assertEquals("Invalid request", response.getBody().getMessage());
    }

    @Test
    void handleValidationExceptions() {
            BindingResult bindingResult = mock(BindingResult.class);
            FieldError fieldError1 = new FieldError("objectName", "fieldName1", "Error message 1");
            FieldError fieldError2 = new FieldError("objectName", "fieldName2", "Error message 2");
            when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError1, fieldError2));

            MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);
            ResponseEntity<ApiResponse<Map<String, String>>> response = handler.handleValidationExceptions(ex);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals("error", response.getBody().getStatus());
            assertEquals("VALIDATION_ERROR", response.getBody().getCode());
            assertEquals("Invalid request parameters", response.getBody().getMessage());
            assertNotNull(response.getBody().getDetails());
            assertEquals("Error message 1", response.getBody().getDetails().get("fieldName1"));
            assertEquals("Error message 2", response.getBody().getDetails().get("fieldName2"));
    }

    @Test
    void shouldHandleJsonParseException() {
        HttpMessageNotReadableException exception = new HttpMessageNotReadableException("Malformed JSON", new Exception(), null);
        ResponseEntity<ApiResponse<String>> response = handler.handleJsonParseException(exception);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", response.getBody().getStatus());
        assertEquals("INVALID_JSON", response.getBody().getCode());
        assertEquals("Malformed JSON request", response.getBody().getMessage());

    }

    @Test
    void shouldHandleGenericException() {
        Exception exception = new Exception("Something happened");
        ResponseEntity<ApiResponse<String>> response = handler.handleGenericException(exception);
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("error", response.getBody().getStatus());
        assertEquals("INTERNAL_ERROR", response.getBody().getCode());
        assertEquals("Internal server error", response.getBody().getMessage());
    }
}
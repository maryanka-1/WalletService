package org.example.game.walletservice.model;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@RequiredArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private final String status;
    private final T data;
    private final String code;
    private final String message;
    private final Map<String, String> details;
    private final Instant timestamp = Instant.now();

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("success", data, null, null, null);
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>("error", null, code, message, null);
    }

    public static <T> ApiResponse<T> error(String code, String message, Map<String, String> details) {
        return new ApiResponse<>("error", null, code, message, details);
    }
}

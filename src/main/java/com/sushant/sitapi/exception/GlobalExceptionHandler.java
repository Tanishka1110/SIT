package com.sushant.sitapi.exception;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Centralised exception handling for all REST controllers.
 * Returns structured JSON error responses with appropriate HTTP status codes.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── Validation failures (400) ───────────────────────────────────────────

    /**
     * Handles {@code @Valid} constraint violations on request bodies.
     * Returns HTTP 400 with a map of field → error message.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        log.warn("Validation failed: {}", fieldErrors);

        ErrorResponse body = ErrorResponse.builder()
                .isSuccess(false)
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Failed")
                .message("One or more fields are invalid")
                .details(fieldErrors)
                .timestamp(Instant.now().toString())
                .build();

        return ResponseEntity.badRequest().body(body);
    }

    // ── Malformed JSON / missing body (400) ────────────────────────────────

    /**
     * Handles unreadable or malformed JSON in the request body.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Malformed request body: {}", ex.getMessage());

        ErrorResponse body = ErrorResponse.builder()
                .isSuccess(false)
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message("Request body is missing or contains invalid JSON")
                .timestamp(Instant.now().toString())
                .build();

        return ResponseEntity.badRequest().body(body);
    }

    // ── Catch-all runtime exceptions (500) ─────────────────────────────────

    /**
     * Handles any unexpected runtime exception to prevent internal details leaking.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.builder()
                .isSuccess(false)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal Server Error")
                .message("An unexpected error occurred. Please try again later.")
                .timestamp(Instant.now().toString())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    // ── Inner error response DTO ────────────────────────────────────────────

    /**
     * Structured error payload returned for all handled exceptions.
     */
    @Data
    @Builder
    public static class ErrorResponse {

        private boolean isSuccess;
        private int status;
        private String error;
        private String message;
        private Map<String, String> details;
        private String timestamp;
    }
}

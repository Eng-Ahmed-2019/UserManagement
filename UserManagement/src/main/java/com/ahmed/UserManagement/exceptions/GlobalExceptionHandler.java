package com.ahmed.UserManagement.exceptions;

import java.util.Map;
import java.util.HashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(RuntimeException.class)
        public ResponseEntity<String> handleException(RuntimeException ex) {
                return ResponseEntity
                                .badRequest()
                                .body(ex.getMessage());
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<String> handleAnyException(Exception ex) {
                return ResponseEntity
                                .badRequest()
                                .body(ex.getMessage());
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<Map<String, String>> handleIllegalArgument(
                        IllegalArgumentException ex) {
                return ResponseEntity
                                .badRequest()
                                .body(Map.of("error", ex.getMessage()));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, String>> handleValidation(
                        MethodArgumentNotValidException ex) {

                Map<String, String> errors = new HashMap<>();

                ex.getBindingResult()
                                .getFieldErrors()
                                .forEach(error -> errors.put(
                                                error.getField(),
                                                error.getDefaultMessage()));

                return ResponseEntity
                                .badRequest()
                                .body(errors);
        }

        @ExceptionHandler(RateLimitExceededException.class)
        public ResponseEntity<Map<String, String>> handleRateLimit(
                        RateLimitExceededException ex) {

                return ResponseEntity
                                .status(HttpStatus.TOO_MANY_REQUESTS)
                                .body(Map.of("error", ex.getMessage()));
        }
}
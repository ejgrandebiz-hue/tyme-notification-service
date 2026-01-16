package com.tyme.notification.exception;

import com.tyme.notification.model.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Add this to handle validation errors (the missing userId case)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(MethodArgumentNotValidException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        // Optional: Extract specific field errors to make the message more helpful
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ApiError error = new ApiError(
                "BAD_REQUEST",
                String.valueOf(status.value()),
                "Validation failed: " + details,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiError> handleUserNotFound(UserNotFoundException ex) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        ApiError error = new ApiError("NOT_FOUND", String.valueOf(status.value()), ex.getMessage(), LocalDateTime.now());
        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(NotificationException.class)
    public ResponseEntity<ApiError> handleNotificationFailure(NotificationException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ApiError error = new ApiError("BAD_REQUEST", String.valueOf(status.value()), ex.getMessage(), LocalDateTime.now());
        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneralException(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ApiError error = new ApiError("INTERNAL_SERVER_ERROR", String.valueOf(status.value()), "An unexpected error occurred", LocalDateTime.now());
        return new ResponseEntity<>(error, status);
    }
}
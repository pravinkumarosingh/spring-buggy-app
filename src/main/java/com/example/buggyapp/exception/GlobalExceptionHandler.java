package com.example.buggyapp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * BUG (#29): There is NO dedicated @ExceptionHandler for ResourceNotFoundException here.
 * As a result, every "not found" case in the app falls through to the generic
 * handleGenericException() below and is returned to the client as
 * HTTP 500 Internal Server Error instead of the correct HTTP 404 Not Found - a common
 * REST API design bug that breaks client error-handling logic (e.g. front-end code that
 * branches on 404 vs 500).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception ex) {
        // BUG (#14 - related): The exception is neither logged nor does its message /
        // stack trace get recorded anywhere. In production this means real failures
        // (NPEs, DB errors, the ResourceNotFoundException itself) are invisible to
        // monitoring/alerting - only the generic message below ever reaches the client
        // or any log file.
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Something went wrong");
    }
}

package com.smartbank.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, String>>  handleAccountNotFoundException(AccountNotFoundException exception){
        Map<String, String>  error =  Map.of(
                "error" , "ACCOUNT_NOT_FOUND",
                "message", exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);

    }


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidAmount(
            IllegalArgumentException exception) {

        Map<String, String> error = Map.of(
                "error", "INVALID_AMOUNT",
                "message", exception.getMessage()
        );

        return ResponseEntity
                .badRequest()
                .body(error);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<Map<String, String>> handleInsufficientBalance(
            InsufficientBalanceException exception) {

        Map<String, String> error = Map.of(
                "error", "INSUFFICIENT_BALANCE",
                "message", exception.getMessage()
        );

        return ResponseEntity
                .badRequest()
                .body(error);
    }


}

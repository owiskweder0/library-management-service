package com.library.management.exception;

import org.springframework.http.HttpStatus;

@ApiError(status = HttpStatus.CONFLICT)
public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String message) {
        super(message);
    }
}
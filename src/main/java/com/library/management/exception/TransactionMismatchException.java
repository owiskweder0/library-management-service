package com.library.management.exception;

import org.springframework.http.HttpStatus;

@ApiError(status = HttpStatus.CONFLICT)
public class TransactionMismatchException extends IllegalStateException {
    public TransactionMismatchException(String message) {
        super(message);
    }
}
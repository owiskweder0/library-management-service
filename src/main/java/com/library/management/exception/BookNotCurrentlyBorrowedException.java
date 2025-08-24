package com.library.management.exception;

import org.springframework.http.HttpStatus;

@ApiError(status = HttpStatus.CONFLICT)
public class BookNotCurrentlyBorrowedException extends IllegalStateException {
    public BookNotCurrentlyBorrowedException(String message) {
        super(message);
    }
}
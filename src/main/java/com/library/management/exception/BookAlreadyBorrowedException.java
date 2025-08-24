package com.library.management.exception;

import org.springframework.http.HttpStatus;

@ApiError(status = HttpStatus.CONFLICT)
public class BookAlreadyBorrowedException extends IllegalStateException {
    public BookAlreadyBorrowedException(String message) {
        super(message);
    }
}
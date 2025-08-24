package com.library.management.exception;

import org.springframework.http.HttpStatus;

@ApiError(status = HttpStatus.CONFLICT)
public class BorrowerAlreadyExistsException extends RuntimeException {
    public BorrowerAlreadyExistsException(String message) {
        super(message);
    }
}
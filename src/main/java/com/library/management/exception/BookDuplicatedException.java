package com.library.management.exception;

import org.springframework.http.HttpStatus;

@ApiError(status = HttpStatus.BAD_REQUEST)
public class BookDuplicatedException extends RuntimeException  {
    public BookDuplicatedException(String message) {
        super(message);
    }
}
package com.library.management.dto.response;

import com.library.management.model.BookStatus;

import java.util.UUID;

public record BookInstanceResponse(UUID id, String isbn, String title, String author, BookStatus status) {}

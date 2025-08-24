package com.library.management.dto.response;

import com.library.management.model.BookStatus;

import java.util.UUID;

public record TransactionResponse(UUID id, UUID borrowerId, UUID bookInstanceId, BookStatus status) {}

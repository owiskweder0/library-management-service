package com.library.management.dto.request;

import java.util.UUID;

public record BorrowRequest(UUID borrowerId, UUID bookInstanceId) {}

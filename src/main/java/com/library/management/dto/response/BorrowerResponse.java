package com.library.management.dto.response;

import java.util.UUID;

public record BorrowerResponse(UUID id, String firstName, String lastName, String email) {}

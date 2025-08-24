package com.library.management.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

public record RegisterBookRequest(
        @NotEmpty(message = "ISBN cannot be empty")
        @Pattern(regexp = "^(?:ISBN(?:-1[03])?:?\s?)?(?=[0-9X]{10}$|(?=(?:[0-9]+[-\s]){3})[-\s0-9X]{13}$|97[89][0-9]{10}$)(?:[0-9]{1,5}[-\s]?){2}[0-9]{1,7}[-\s]?[0-9X]$",
                message = "Invalid ISBN format")
        @Schema(example = "9361915799")
        String isbn,
        @NotEmpty(message = "Title cannot be empty")
        String title,
        @NotEmpty(message = "Author cannot be empty")
        String author) {}
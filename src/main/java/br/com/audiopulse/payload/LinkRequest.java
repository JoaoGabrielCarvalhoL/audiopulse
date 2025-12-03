package br.com.audiopulse.payload;

import jakarta.validation.constraints.NotBlank;

public record LinkRequest(
        @NotBlank(message = "The field url cannot be empty, blank or null.")
        String url) { }

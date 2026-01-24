package com.example.auth.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
    @NotBlank(message = "El refresh token es obligatorio")
    String refreshToken
) {
}

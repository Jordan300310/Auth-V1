package com.example.auth.auth.dto;

public record AuthResponse(
    String username,
    String message,
    String accessToken,
    String refreshToken
) {
}

package com.example.auth.auth.dto;

public record TokenResponse(
    String username,
    String message,
    String token
    ) {
}

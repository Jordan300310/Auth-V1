package com.example.auth.auth.dto;

// Respuesta simplificada de autenticación: solo token
public record AuthResponse(
    String username,
    String message,
    String token
) {
}

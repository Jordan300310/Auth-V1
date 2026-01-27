package com.example.auth.auth.exception;

// Excepción única y simple para todos los errores de autenticación
public class AuthException extends RuntimeException {
    public AuthException(String mensaje) {
        super(mensaje);
    }
}

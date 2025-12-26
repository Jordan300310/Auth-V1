package com.example.auth.auth.service;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.auth.auth.dto.LoginRequest;
import com.example.auth.auth.dto.RegisterRequest;
import com.example.auth.auth.dto.TokenResponse;
import com.example.auth.auth.repository.UserRepository;
import com.example.auth.auth.security.JwUntil;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
@Transactional
@RequiredArgsConstructor
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwUntil jwt;
    

    @SuppressWarnings("null")
    public TokenResponse register(RegisterRequest request) {
        var existing = userRepository.findByUsername(request.username());
        if (existing.isPresent()) {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        }
 
        var user = request.toEntity(encoder);
        userRepository.save(user);
        String token = jwt.generateToken(user.getUsername());
        return new TokenResponse(
            user.getUsername(),
            "Registro exitoso", 
            token);
    }

    public TokenResponse login(LoginRequest request) {
        var user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("Usario no encontrado"));

        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        String token = jwt.generateToken(user.getUsername());
        return new TokenResponse(
            user.getUsername(),
            "Login exitoso", 
            token);

    }
}

package com.example.auth.auth.service;


import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.auth.auth.dto.AuthResponse;
import com.example.auth.auth.dto.ChangePasswordRequest;
import com.example.auth.auth.dto.LoginRequest;
import com.example.auth.auth.dto.LogoutRequest;
import com.example.auth.auth.dto.RefreshTokenRequest;
import com.example.auth.auth.dto.RegisterRequest;
import com.example.auth.auth.exception.InvalidCredentialsException;
import com.example.auth.auth.exception.RefreshTokenException;
import com.example.auth.auth.exception.UserAlreadyExistsException;
import com.example.auth.auth.exception.UserNotFoundException;
import com.example.auth.auth.models.RefreshToken;
import com.example.auth.auth.models.Role;
import com.example.auth.auth.repository.RefreshTokenRepository;
import com.example.auth.auth.repository.UserRepository;
import com.example.auth.auth.security.JwtUtil;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
@Transactional
@RequiredArgsConstructor
@Service
public class UserService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    @Value("${jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;
    

    @SuppressWarnings("null")
    public AuthResponse register(RegisterRequest request) {
        var existing = userRepository.findByUsername(request.username());
        if (existing.isPresent()) {
            throw new UserAlreadyExistsException("El nombre de usuario ya está en uso");
        }
 
        var user = request.toEntity(encoder);
        user.getRoles().add(Role.USER);
        userRepository.save(user);
        revokeAllRefreshTokens(user);
        String accessToken = jwt.generateAccessToken(user.getUsername(), rolesToList(user));
        String refreshToken = createRefreshToken(user).getToken();
        return new AuthResponse(
            user.getUsername(),
            "Registro exitoso", 
            accessToken,
            refreshToken);
    }

    public AuthResponse login(LoginRequest request) {
        var user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Contraseña incorrecta");
        }

        revokeAllRefreshTokens(user);
        String accessToken = jwt.generateAccessToken(user.getUsername(), rolesToList(user));
        String refreshToken = createRefreshToken(user).getToken();
        return new AuthResponse(
            user.getUsername(),
            "Login exitoso", 
            accessToken,
            refreshToken);

    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new RefreshTokenException("Refresh token inválido"));

        if (stored.isRevoked()) {
            throw new RefreshTokenException("Refresh token revocado");
        }

        if (stored.getExpiryDate().isBefore(Instant.now())) {
            throw new RefreshTokenException("Refresh token expirado");
        }

        var user = stored.getUser();
        String accessToken = jwt.generateAccessToken(user.getUsername(), rolesToList(user));
        return new AuthResponse(user.getUsername(), "Token renovado", accessToken, stored.getToken());
    }

    public void logout(LogoutRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new RefreshTokenException("Refresh token inválido"));
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
    }

    public void changePassword(ChangePasswordRequest request, String username) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        if (!encoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Contraseña actual incorrecta");
        }

        user.setPassword(encoder.encode(request.newPassword()));
        userRepository.save(user);
        revokeAllRefreshTokens(user);
    }

    private RefreshToken createRefreshToken(com.example.auth.auth.models.User user) {
        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(Instant.now().plusMillis(refreshTokenExpirationMs));
        token.setRevoked(false);
        return refreshTokenRepository.save(token);
    }

    private void revokeAllRefreshTokens(com.example.auth.auth.models.User user) {
        var tokens = refreshTokenRepository.findAllByUser(user);
        if (!tokens.isEmpty()) {
            tokens.forEach(t -> t.setRevoked(true));
            refreshTokenRepository.saveAll(tokens);
        }
    }

    private List<String> rolesToList(com.example.auth.auth.models.User user) {
        return user.getRoles().stream().map(Enum::name).toList();
    }
}

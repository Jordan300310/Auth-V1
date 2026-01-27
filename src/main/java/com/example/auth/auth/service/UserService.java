package com.example.auth.auth.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.auth.auth.dto.AuthResponse;
import com.example.auth.auth.dto.LoginRequest;
import com.example.auth.auth.dto.RegisterRequest;
import com.example.auth.auth.exception.AuthException;
import com.example.auth.auth.models.Role;
import com.example.auth.auth.models.User;
import com.example.auth.auth.repository.UserRepository;
import com.example.auth.auth.security.JwtUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new AuthException("El nombre de usuario ya está en uso");
        }
        
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new AuthException("El email ya está registrado");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setNombreCompleto(request.nombreCompleto());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.getRoles().add(Role.USER);
        
        userRepository.save(user);
        String token = jwtUtil.generateToken(user.getUsername(), rolesToList(user));

        return new AuthResponse(
            user.getUsername(),
            "Registro exitoso",
            token
        );
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new AuthException("Usuario o contraseña incorrectos"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new AuthException("Usuario o contraseña incorrectos");
        }

        String token = jwtUtil.generateToken(user.getUsername(), rolesToList(user));
        return new AuthResponse(
            user.getUsername(),
            "Login exitoso",
            token
        );
    }

    public void changePassword(String username, String passwordActual, String passwordNueva) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("Usuario no encontrado"));

        if (!passwordEncoder.matches(passwordActual, user.getPassword())) {
            throw new AuthException("Contraseña actual incorrecta");
        }

        user.setPassword(passwordEncoder.encode(passwordNueva));
        userRepository.save(user);
    }

    // Método helper para convertir roles a lista de strings
    private List<String> rolesToList(User user) {
        return user.getRoles().stream()
                .map(Enum::name)
                .toList();
    }
}

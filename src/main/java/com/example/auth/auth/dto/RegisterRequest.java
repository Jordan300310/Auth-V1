package com.example.auth.auth.dto;

import com.example.auth.auth.models.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;

public record RegisterRequest(
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    String username,
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
    String password,
    String token
    ) {
    public User toEntity(PasswordEncoder encoder) {
      User u = new User();
      u.setUsername(this.username);
      u.setPassword(encoder.encode(this.password));
      return u;
    }
}

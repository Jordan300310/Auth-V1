package com.example.auth.auth.dto;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.auth.auth.models.User;

public record RegisterRequest(
    String username, 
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

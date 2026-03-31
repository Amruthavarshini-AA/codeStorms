package com.foodapp.service;

import com.foodapp.entity.User;
import com.foodapp.exception.BadRequestException;
import com.foodapp.exception.UnauthorizedException;
import com.foodapp.repo.UserRepository;
import com.foodapp.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  public AuthToken signup(String email, String password) {
    if (userRepository.existsByEmailIgnoreCase(email)) {
      throw new BadRequestException("Email is already registered.");
    }

    if (password == null || password.length() < 6) {
      throw new BadRequestException("Password must be at least 6 characters.");
    }

    User user = new User(
        email.trim().toLowerCase(),
        passwordEncoder.encode(password),
        "ROLE_USER"
    );
    userRepository.save(user);

    String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
    return new AuthToken(user.getId(), user.getEmail(), user.getRole(), token);
  }

  public AuthToken login(String email, String password) {
    User user = userRepository.findByEmailIgnoreCase(email.trim().toLowerCase())
        .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

    boolean ok = passwordEncoder.matches(password, user.getPasswordHash());
    if (!ok) {
      throw new UnauthorizedException("Invalid email or password.");
    }

    String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
    return new AuthToken(user.getId(), user.getEmail(), user.getRole(), token);
  }

  public record AuthToken(Long userId, String email, String role, String token) {
  }
}


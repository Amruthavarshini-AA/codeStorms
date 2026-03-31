package com.foodapp.controller;

import com.foodapp.service.AuthService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {
  private static final Logger log = LoggerFactory.getLogger(AuthController.class);

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/signup")
  public AuthService.AuthToken signup(@RequestBody SignupRequest request) {
    log.info("Signup request for email={}", request.email());
    return authService.signup(request.email(), request.password());
  }

  @PostMapping("/login")
  public AuthService.AuthToken login(@RequestBody LoginRequest request) {
    log.info("Login request for email={}", request.email());
    return authService.login(request.email(), request.password());
  }

  public record SignupRequest(
      @Email @NotBlank String email,
      @NotBlank @Size(min = 6, max = 72) String password
  ) {
  }

  public record LoginRequest(
      @Email @NotBlank String email,
      @NotBlank String password
  ) {
  }
}


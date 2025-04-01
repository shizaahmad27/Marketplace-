package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.dto.LoginRequest;
import no.ntnu.aganBackend.persistence.dto.SignInRequest;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import no.ntnu.aganBackend.service.UserAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserAuthService userAuthService;

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AuthController.class);
  public AuthController(UserAuthService userAuthService) {
    this.userAuthService = userAuthService;
  }

  @Operation(summary = "Sign in a user")
  @PostMapping("/signIn")
  public ResponseEntity<Map<String, Object>> signIn(@RequestBody SignInRequest request) {
    try {
      logger.debug("Received registration request for email: {}", request.getEmail());

      userAuthService.registerUser(
              request.getFirstname(),
              request.getLastname(),
              request.getUsername(),
              request.getPassword(),
              request.getEmail()
      );
      return ResponseEntity.ok().body(Map.of("message", "User registered successfully"));
    } catch (Exception e) {
      logger.error("Registration failed", e);
      return ResponseEntity.badRequest()
          .body(Map.of("message", "Failed to register user: " + e.getMessage()));
    }
  }

  @Operation(summary = "Log in a user")
  @PostMapping("/login")
  public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
    try {
      User user = userAuthService.login(request.getEmail(), request.getPassword());

      return ResponseEntity.ok()
          .body(Map.of("message", "User logged in successfully", "user", user));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(Map.of("message", "Failed to log in user: " + e.getMessage(), "user", null));
    }
  }
}

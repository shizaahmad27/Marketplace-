package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.dto.LoginRequest;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import no.ntnu.aganBackend.service.UserAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private UserAuthService userAuthService;

  @Operation(summary = "Sign in a user")
  @PostMapping("/signIn")
  public ResponseEntity<Map<String, Object>> signIn(List<Map<String, String>> signInInfo) {
    try {
      userAuthService.registerUser(signInInfo.getFirst().get("firstname"),
          signInInfo.getFirst().get("lastname"), signInInfo.getFirst().get("username"),
          signInInfo.getFirst().get("password"), signInInfo.getFirst().get("email")
      );
      return ResponseEntity.ok().body(Map.of("message", "User registered successfully"));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(Map.of("message", "Failed to register user: " + e.getMessage()));
    }
  }

  @Operation(summary = "Log in a user")
  @PostMapping("/logIn")
  public ResponseEntity<Map<String, Object>> login(LoginRequest request) {
    try {
      User user = userAuthService.login(request.getEmail(), request.getPassword());
      return ResponseEntity.ok()
          .body(Map.of("message", "User registered successfully", "user", user));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(Map.of("message", "Failed to log in user: " + e.getMessage(), "user", null));
    }
  }
}

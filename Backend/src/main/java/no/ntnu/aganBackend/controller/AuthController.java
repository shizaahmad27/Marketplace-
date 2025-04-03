// src/main/java/no/ntnu/aganBackend/controller/AuthController.java
package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.dto.LoginRequest;
import no.ntnu.aganBackend.persistence.dto.SignInRequest;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import no.ntnu.aganBackend.service.CustomUserDetailsService;
import no.ntnu.aganBackend.service.UserAuthService;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserAuthService userAuthService;
  private final UserRepository userRepository;
  private final JwtTokenUtil jwtTokenUtil;

  private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AuthController.class);

  public AuthController(UserAuthService userAuthService, UserRepository userRepository, JwtTokenUtil jwtTokenUtil) {
    this.userAuthService = userAuthService;
    this.userRepository = userRepository;
    this.jwtTokenUtil = jwtTokenUtil;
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

  @PostMapping("/login")
  public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
      try {
          User user = userAuthService.login(request.getEmail(), request.getPassword());

          // Instantiate CustomUserDetailsService to load UserDetails from the authenticated user.
          CustomUserDetailsService customUserDetailsService = new CustomUserDetailsService(userRepository);
          UserDetails userDetails = customUserDetailsService.loadUserByUsername(user.getEmail());

          // Generate JWT token using JwtTokenUtil.
          String token = jwtTokenUtil.generateToken(userDetails);

          // Create a mutable map to avoid null value issues
          Map<String, Object> responseBody = new HashMap<>();
          responseBody.put("message", "User logged in successfully");
          responseBody.put("user", user);
          responseBody.put("token", token);

          return ResponseEntity.ok().body(responseBody);
      } catch (Exception e) {
          Map<String, Object> errorResponse = new HashMap<>();
          errorResponse.put("message", "Failed to log in user: " + e.getMessage());
          errorResponse.put("user", null);  // This is explicitly null but in a mutable map

          return ResponseEntity.badRequest().body(errorResponse);
      }
  }

  @GetMapping("/users")
  @Operation(summary = "Get all users", description = "Retrieves all users from the database")
  public ResponseEntity<List<User>> getAllUsers() {
    try {
      logger.info("Fetching all users");
      List<User> users = userRepository.findAllUsers();
      logger.info("Found {} users", users.size());
      return ResponseEntity.ok(users);
    } catch (Exception e) {
      logger.error("Error fetching all users: {}", e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }
  }

  @GetMapping("/profile")
  public ResponseEntity<User> profile(Principal principal) {
    User user = userRepository.findUserByEmail(principal.getName());
    return ResponseEntity.ok(user);
  }

}

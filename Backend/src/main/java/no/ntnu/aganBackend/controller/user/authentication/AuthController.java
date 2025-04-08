package no.ntnu.aganBackend.controller.user.authentication;

import io.swagger.v3.oas.annotations.Operation;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.auth.LoginRequest;
import no.ntnu.aganBackend.persistence.dto.auth.SignInRequest;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.service.user.CustomUserDetailsService;
import no.ntnu.aganBackend.service.user.UserAuthService;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import no.ntnu.aganBackend.persistence.dto.update.UpdateProfileRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserAuthService userAuthService;
  private final UserRepository userRepository;
  private final JwtTokenUtil jwtTokenUtil;
  private final PasswordEncoder passwordEncoder;
  private final JdbcTemplate jdbcTemplate;

  private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AuthController.class);

  public AuthController(UserAuthService userAuthService, UserRepository userRepository, JwtTokenUtil jwtTokenUtil, PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate) {
    this.userAuthService = userAuthService;
    this.userRepository = userRepository;
    this.jwtTokenUtil = jwtTokenUtil;
    this.passwordEncoder = passwordEncoder;
    this.jdbcTemplate = jdbcTemplate;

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
          logger.info("generated token" + token);

          logger.info("User {} logged in successfully", user.getId());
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

  @PutMapping("/profile")
  public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody UpdateProfileRequest request, Principal principal) {
      try {
          String email = principal.getName();
          User user = userRepository.findUserByEmail(email);
          if (user == null) {
              return ResponseEntity.status(HttpStatus.NOT_FOUND)
                      .body(Map.of("message", "User not found"));
          }

          user.setFirstname(request.getFirstname());
          user.setLastname(request.getLastname());
          user.setUsername(request.getUsername());

          if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
              if (request.getCurrentPassword() == null || request.getCurrentPassword().isEmpty()) {
                  return ResponseEntity.badRequest().body(Map.of("message", "Current password is required to change password"));
              }
              if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                  return ResponseEntity.badRequest().body(Map.of("message", "Current password is incorrect"));
              }
              if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                  return ResponseEntity.badRequest().body(Map.of("message", "New password and confirmation do not match"));
              }
              user.setPassword(passwordEncoder.encode(request.getNewPassword()));
          }

          boolean updated = userAuthService.updateUser(user);
          if (!updated) {
              return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                      .body(Map.of("message", "Failed to update profile"));
          }

          return ResponseEntity.ok(Map.of("message", "Profile updated successfully", "user", user));
      } catch (Exception e) {
          logger.error("Profile update error: {}", e.getMessage(), e);
          return ResponseEntity.badRequest().body(Map.of("message", "Failed to update profile: " + e.getMessage()));
      }
  }
@DeleteMapping("/{userId}")
public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long userId) {
  // method implementation
    logger.info("Received request to delete user with ID: {}", userId);
    try {
      User currentUser = userRepository.findUserById(userId);

      if (currentUser == null) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Current user not found"));
      }

      boolean deleted = userAuthService.deleteUser(userId);
      if (!deleted) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Failed to delete user"));
      }

      return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    } catch (Exception e) {
      logger.error("Error deleting user: {}", e.getMessage(), e);
      return ResponseEntity.badRequest().body(Map.of("message", "Failed to delete user: " + e.getMessage()));
    }
  }
  @PutMapping("/{userId}/role")
  public ResponseEntity<Map<String, Object>> editRoleById(@PathVariable Long userId, @RequestBody Map<String, String> roleMap) {
    String newRole = roleMap.get("role");
    try {
      boolean updated = userRepository.editRoleByID(userId, Role.valueOf(newRole));
      if (updated) {
        return ResponseEntity.ok(Map.of("message", "Role updated successfully"));
      } else {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Failed to update role"));
      }
    } catch (Exception e) {
      logger.error("Error updating role for user with id {}: {}", userId, e.getMessage());
      return ResponseEntity.badRequest().body(Map.of("message", "Failed to update role: " + e.getMessage()));
    }
  }
}


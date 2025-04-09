package no.ntnu.aganBackend.controller.user.authentication;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.auth.LoginRequest;
import no.ntnu.aganBackend.persistence.dto.auth.SignInRequest;
import no.ntnu.aganBackend.persistence.dto.update.UpdateProfileRequest;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.service.user.CustomUserDetailsService;
import no.ntnu.aganBackend.service.user.UserAuthService;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;

@Tag(name = "Authentication", description = "Endpoints for user authentication and management")
@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

  private final UserAuthService userAuthService;
  private final UserRepository userRepository;
  private final JwtTokenUtil jwtTokenUtil;
  private final PasswordEncoder passwordEncoder;
  private final JdbcTemplate jdbcTemplate;

  public AuthController(UserAuthService userAuthService, UserRepository userRepository,
                        JwtTokenUtil jwtTokenUtil, PasswordEncoder passwordEncoder,
                        JdbcTemplate jdbcTemplate) {
    this.userAuthService = userAuthService;
    this.userRepository = userRepository;
    this.jwtTokenUtil = jwtTokenUtil;
    this.passwordEncoder = passwordEncoder;
    this.jdbcTemplate = jdbcTemplate;
  }

  @Operation(summary = "Register a new user", description = "Creates a new user account")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "User registered successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input or user already exists")
  })
  @PostMapping("/signIn")
  public ResponseEntity<Map<String, Object>> signIn(@RequestBody SignInRequest request) {
    try {
      LOGGER.info("Processing registration request for email: {}", request.getEmail());
      userAuthService.registerUser(
              request.getFirstname(),
              request.getLastname(),
              request.getUsername(),
              request.getPassword(),
              request.getEmail()
      );
      LOGGER.info("User registered successfully with email: {}", request.getEmail());
      return ResponseEntity.ok().body(Map.of("message", "User registered successfully"));
    } catch (Exception e) {
      LOGGER.error("Registration failed for email {}: {}", request.getEmail(), e.getMessage());
      return ResponseEntity.badRequest()
              .body(Map.of("message", "Failed to register user: " + e.getMessage()));
    }
  }

  @Operation(summary = "Login user", description = "Authenticates user and returns JWT token")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Login successful"),
      @ApiResponse(responseCode = "400", description = "Invalid credentials")
  })
  @PostMapping("/login")
  public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
    try {
      LOGGER.info("Processing login request for email: {}", request.getEmail());
      User user = userAuthService.login(request.getEmail(), request.getPassword());

      CustomUserDetailsService customUserDetailsService = new CustomUserDetailsService(userRepository);
      UserDetails userDetails = customUserDetailsService.loadUserByUsername(user.getEmail());

      String token = jwtTokenUtil.generateToken(userDetails);
      LOGGER.info("User ID: {} logged in successfully", user.getId());

      Map<String, Object> responseBody = new HashMap<>();
      responseBody.put("message", "User logged in successfully");
      responseBody.put("user", user);
      responseBody.put("token", token);

      return ResponseEntity.ok().body(responseBody);
    } catch (Exception e) {
      LOGGER.error("Login failed for email {}: {}", request.getEmail(), e.getMessage());
      Map<String, Object> errorResponse = new HashMap<>();
      errorResponse.put("message", "Failed to log in user: " + e.getMessage());
      errorResponse.put("user", null);

      return ResponseEntity.badRequest().body(errorResponse);
    }
  }

  @Operation(summary = "Get all users", description = "Retrieves all users from the database")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved users"),
      @ApiResponse(responseCode = "500", description = "Server error")
  })
  @GetMapping("/users")
  public ResponseEntity<List<User>> getAllUsers() {
    try {
      LOGGER.info("Fetching all users");
      List<User> users = userRepository.findAllUsers();
      LOGGER.info("Found {} users", users.size());
      return ResponseEntity.ok(users);
    } catch (Exception e) {
      LOGGER.error("Error fetching all users: {}", e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }
  }

  @Operation(summary = "Get user profile", description = "Retrieves the profile of the authenticated user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
      @ApiResponse(responseCode = "404", description = "User not found")
  })
  @GetMapping("/profile")
  public ResponseEntity<User> profile(Principal principal) {
    LOGGER.info("Fetching profile for user: {}", principal.getName());
    User user = userRepository.findUserByEmail(principal.getName());
    if (user == null) {
      LOGGER.warn("Profile not found for user: {}", principal.getName());
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(user);
  }

  @Operation(summary = "Update user profile", description = "Updates the profile of the authenticated user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input"),
      @ApiResponse(responseCode = "404", description = "User not found"),
      @ApiResponse(responseCode = "500", description = "Server error")
  })
  @PutMapping("/profile")
  public ResponseEntity<Map<String, Object>> updateProfile(
          @RequestBody UpdateProfileRequest request, Principal principal) {
    try {
      String email = principal.getName();
      LOGGER.info("Updating profile for user: {}", email);
      User user = userRepository.findUserByEmail(email);
      if (user == null) {
        LOGGER.warn("User not found for profile update: {}", email);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "User not found"));
      }

      user.setFirstname(request.getFirstname());
      user.setLastname(request.getLastname());
      user.setUsername(request.getUsername());

      if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
        if (request.getCurrentPassword() == null || request.getCurrentPassword().isEmpty()) {
          return ResponseEntity.badRequest()
                  .body(Map.of("message", "Current password is required to change password"));
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
          LOGGER.warn("Incorrect current password provided for user: {}", email);
          return ResponseEntity.badRequest()
                  .body(Map.of("message", "Current password is incorrect"));
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
          return ResponseEntity.badRequest()
                  .body(Map.of("message", "New password and confirmation do not match"));
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
      }

      boolean updated = userAuthService.updateUser(user);
      if (!updated) {
        LOGGER.error("Failed to update profile for user: {}", email);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to update profile"));
      }

      LOGGER.info("Profile updated successfully for user: {}", email);
      return ResponseEntity.ok(Map.of("message", "Profile updated successfully", "user", user));
    } catch (Exception e) {
      LOGGER.error("Profile update error: {}", e.getMessage(), e);
      return ResponseEntity.badRequest()
              .body(Map.of("message", "Failed to update profile: " + e.getMessage()));
    }
  }

  @Operation(summary = "Delete user", description = "Deletes a user by ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "User deleted successfully"),
      @ApiResponse(responseCode = "404", description = "User not found"),
      @ApiResponse(responseCode = "500", description = "Server error")
  })
  @DeleteMapping("/{userId}")
  public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long userId) {
    LOGGER.info("Attempting to delete user with ID: {}", userId);
    try {
      User currentUser = userRepository.findUserById(userId);

      if (currentUser == null) {
        LOGGER.warn("User not found for deletion with ID: {}", userId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("message", "Current user not found"));
      }

      boolean deleted = userAuthService.deleteUser(userId);
      if (!deleted) {
        LOGGER.error("Failed to delete user with ID: {}", userId);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Failed to delete user"));
      }

      LOGGER.info("User deleted successfully with ID: {}", userId);
      return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    } catch (Exception e) {
      LOGGER.error("Error deleting user with ID {}: {}", userId, e.getMessage(), e);
      return ResponseEntity.badRequest()
          .body(Map.of("message", "Failed to delete user: " + e.getMessage()));
    }
  }

  @Operation(summary = "Update user role", description = "Updates the role of a specific user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Role updated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input"),
      @ApiResponse(responseCode = "500", description = "Server error")
  })
  @PutMapping("/{userId}/role")
  public ResponseEntity<Map<String, Object>> editRoleById(
          @PathVariable Long userId, @RequestBody Map<String, String> roleMap) {
    String newRole = roleMap.get("role");
    LOGGER.info("Updating role for user ID: {} to {}", userId, newRole);
    try {
      boolean updated = userRepository.editRoleByID(userId, Role.valueOf(newRole));
      if (updated) {
        LOGGER.info("Role updated successfully for user ID: {} to {}", userId, newRole);
        return ResponseEntity.ok(Map.of("message", "Role updated successfully"));
      } else {
        LOGGER.error("Failed to update role for user ID: {} to {}", userId, newRole);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("message", "Failed to update role"));
      }
    } catch (Exception e) {
      LOGGER.error("Error updating role for user ID {}: {}", userId, e.getMessage());
      return ResponseEntity.badRequest()
          .body(Map.of("message", "Failed to update role: " + e.getMessage()));
    }
  }
}
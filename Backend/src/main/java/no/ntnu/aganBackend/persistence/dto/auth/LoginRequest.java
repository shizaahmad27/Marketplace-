package no.ntnu.aganBackend.persistence.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * <h3>LoginRequest</h3>
 * <p>Data Transfer Object that carries login credentials from client to server.</p>
 *
 * Responsibility: Encapsulates the data required for authenticating an existing user in the system.
 *
 * @see {@code User} The entity class this DTO is validated against
 * @see {@code AuthController} The controller that processes this DTO
 * @see {@code AuthService} The service that handles authentication logic with this DTO
 */
@Data
public class LoginRequest {
    /**
     * The user's email address.
     * Used as the identifier for authentication.
     */
    @NotBlank(message = "Email is required")
    private String email;

    /**
     * The user's password in plaintext.
     * Will be verified against the stored encoded password.
     */
    @NotBlank(message = "Password is required")
    private String password;
}
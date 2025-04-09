package no.ntnu.aganBackend.persistence.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * <h3>SignInRequest</h3>
 * <p>Data Transfer Object that carries user registration information from client to server.</p>
 *
 * Responsibility: Encapsulates the data required for creating a new user account in the system.
 *
 * @see {@code User} The entity class this DTO is mapped to
 * @see {@code AuthController} The controller that processes this DTO
 * @see {@code AuthService} The service that handles business logic with this DTO
 */
@Data
public class SignInRequest {
    /**
     * The user's first name.
     * Required for user identification and personalization.
     */
    @NotBlank(message = "First name is required")
    private String firstname;

    /**
     * The user's last name.
     * Required for user identification.
     */
    @NotBlank(message = "Last name is required")
    private String lastname;

    /**
     * The user's chosen username.
     * Used for authentication and system identification.
     */
    @NotBlank(message = "Username is required")
    private String username;

    /**
     * The user's email address.
     * Used for communication and can serve as an alternative login identifier.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    /**
     * The user's password in plaintext.
     * Will be encoded before storage in the database.
     */
    @NotBlank(message = "Password is required")
    private String password;
}
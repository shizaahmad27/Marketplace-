package no.ntnu.aganBackend.persistence.dto.update;

  import jakarta.validation.constraints.NotBlank;
  import lombok.Data;

  /**
   * <h3>UpdateProfileRequest</h3>
   * <p>Data Transfer Object that carries user profile update information from client to server.</p>
   *
   * Responsibility: Encapsulates all fields needed to update an existing user profile, with validation constraints.
   *
   * @see {@code User} The entity class this DTO is mapped to
   * @see {@code UserController} The controller that processes this DTO
   * @see {@code UserService} The service that handles business logic with this DTO
   */
  @Data
  public class UpdateProfileRequest {
    /**
     * The first name of the user.
     * Cannot be blank.
     */
    @NotBlank(message = "First name is required")
    private String firstname;

    /**
     * The last name of the user.
     * Cannot be blank.
     */
    @NotBlank(message = "Last name is required")
    private String lastname;

    /**
     * The username of the user.
     * Cannot be blank.
     */
    @NotBlank(message = "Username is required")
    private String username;

    /**
     * The current password of the user.
     * Required for password change verification.
     * Can be null if no password change is requested.
     */
    private String currentPassword;

    /**
     * The new password to set for the user.
     * Can be null if no password change is requested.
     */
    private String newPassword;

    /**
     * Confirmation of the new password to ensure correct input.
     * Can be null if no password change is requested.
     */
    private String confirmPassword;
  }
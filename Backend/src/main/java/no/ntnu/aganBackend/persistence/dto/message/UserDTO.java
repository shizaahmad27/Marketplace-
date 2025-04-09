package no.ntnu.aganBackend.persistence.dto.message;

import lombok.Data;

/**
 * <h3>UserDTO</h3>
 * <p>Data Transfer Object that carries user information between application layers.</p>
 *
 * Responsibility: Encapsulates basic user data for transfer, particularly in messaging contexts.
 *
 * @see {@code User} The entity class this DTO is mapped from
 * @see {@code UserController} The controller that may use this DTO
 * @see {@code UserService} The service that handles business logic with this DTO
 * @see {@code MessageService} The service that likely uses this DTO for messaging features
 */
@Data
public class UserDTO {
    /**
     * The unique identifier of the user.
     */
    private Long id;

    /**
     * The first name of the user.
     */
    private String firstname;

    /**
     * The last name of the user.
     */
    private String lastname;

    /**
     * The email address of the user.
     * Used for communication and can serve as a username.
     */
    private String email;

    /**
     * Gets the user's unique identifier.
     *
     * @return the user ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the user's unique identifier.
     *
     * @param id the user ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the user's first name.
     *
     * @return the first name
     */
    public String getFirstname() {
        return firstname;
    }

    /**
     * Sets the user's first name.
     *
     * @param firstname the first name to set
     */
    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    /**
     * Gets the user's last name.
     *
     * @return the last name
     */
    public String getLastname() {
        return lastname;
    }

    /**
     * Sets the user's last name.
     *
     * @param lastname the last name to set
     */
    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    /**
     * Gets the user's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email address.
     *
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }
}
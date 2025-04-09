package no.ntnu.aganBackend.persistence.exceptions;


/**
 * <h3>User Not Found Exception</h3>
 * <p>Custom exception class to handle user not found scenarios in the application.</p>
 *
 * Responsibility: Handle user not found exceptions.
 *
 */
public class UserNotFoundException extends RuntimeException {

  /**
   * Constructor for UserNotFoundException with the specified message.
   * @param message
   */

    public UserNotFoundException(String message) {
        super(message);
    }

}
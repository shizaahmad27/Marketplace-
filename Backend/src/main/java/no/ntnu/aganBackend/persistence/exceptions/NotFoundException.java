package no.ntnu.aganBackend.persistence.exceptions;

/**
 * <h3>NotFoundException</h3>
 *
 * <p>Exception thrown when an item cannot be found in the repository.
 * This is a specific type of repository exception for the "not found" case.</p>
 */
public class NotFoundException extends RepositoryException {

  /**
   * Constructs a new NotFoundException with the specified detail message.
   *
   * @param message the detail message
   */
  public NotFoundException(String message) {
    super(message);
  }
}
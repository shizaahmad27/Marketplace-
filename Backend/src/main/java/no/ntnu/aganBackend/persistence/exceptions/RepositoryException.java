package no.ntnu.aganBackend.persistence.exceptions;

/**
 * <h3>Repository Exception</h3>
 *
 * <p>Exception thrown when there is an error in the item repository operations.
 * This is a general exception for various database access issues.</p>
 */
public class RepositoryException extends Exception {

  /**
   * Constructs a new RepositoryException with the specified detail message.
   *
   * @param message the detail message
   */
  public RepositoryException(String message) {
    super(message);
  }

}

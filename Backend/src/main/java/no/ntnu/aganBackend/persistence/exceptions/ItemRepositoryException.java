package no.ntnu.aganBackend.persistence.exceptions;

/**
 * Exception thrown when there is an error in the item repository operations.
 * This is a general exception for various database access issues.
 */
public class ItemRepositoryException extends Exception {

  /**
   * Constructs a new ItemRepositoryException with the specified detail message.
   *
   * @param message the detail message
   */
  public ItemRepositoryException(String message) {
    super(message);
  }

  /**
   * Constructs a new ItemRepositoryException with the specified detail message and cause.
   *
   * @param message the detail message
   * @param cause the cause of this exception
   */
  public ItemRepositoryException(String message, Throwable cause) {
    super(message, cause);
  }
}

package no.ntnu.aganBackend.persistence.exceptions;

/**
 * Exception thrown when an item cannot be found in the repository.
 * This is a specific type of repository exception for the "not found" case.
 */
public class ItemNotFoundException extends ItemRepositoryException {

  /**
   * Constructs a new ItemNotFoundException with the specified detail message.
   *
   * @param message the detail message
   */
  public ItemNotFoundException(String message) {
    super(message);
  }
}
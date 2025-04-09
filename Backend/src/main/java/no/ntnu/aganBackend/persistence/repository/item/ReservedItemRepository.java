package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * <h3>Reserved Item Repository</h3>
 *
 * Repository class for managing item reservation operations in the database.
 * <p>
 * This class provides methods to reserve items for users and cancel existing reservations.
 * It manages the status transitions between AVAILABLE and RESERVED states for items.
 *
 * @see JdbcTemplate
 */

@Repository
public class ReservedItemRepository {

  /**
   * JDBC template for database operations related to item reservations.
   */
  @Autowired
  private JdbcTemplate template;

/**
   * Reserve an item for a user
   *
   * @param itemId the item id
   * @param userId the user id who wants to reserve
   * @return true if successful, false otherwise
   * @throws IllegalArgumentException if itemId or userId is null
   * @throws RepositoryException if a database error occurs
   */
  public boolean reserveItem(Long itemId, Long userId) throws RepositoryException {
      if (itemId == null || userId == null) {
          RepositoryLogger.logInvalidParameter("Item ID and User ID cannot be null");
          throw new IllegalArgumentException("Item ID and User ID cannot be null");
      }

      String sql = "UPDATE items SET status = ?, buyer_id = ? WHERE id = ? AND status = ?;";

      try {
          int rowsAffected = template.update(sql,
                  Status.RESERVED.toString(),
                  userId,
                  itemId,
                  Status.AVAILABLE.toString());

          if (rowsAffected > 0) {
            return true;
          } else {
              RepositoryLogger.logOperation("reserve item",
                  "Failed to reserve item with ID " + itemId + ": item may not be available");
              return false;
          }
      } catch (Exception e) {
          RepositoryLogger.logOperationError("reserve item",
              null, "Database error: " + e.getMessage());
          throw new RepositoryException("Error reserving item: " + e.getMessage());
      }
  }

  /**
   * Cancel reservation for an item
   *
   * @param itemId the item id
   * @return true if successful, false otherwise
   * @throws IllegalArgumentException if itemId is null
   * @throws RepositoryException if a database error occurs
   */
  public boolean cancelReservation(Long itemId) throws RepositoryException {
      if (itemId == null) {
          RepositoryLogger.logInvalidParameter("Item ID cannot be null");
          throw new IllegalArgumentException("Item ID cannot be null");
      }

      String sql = "UPDATE items SET status = ?, buyer_id = NULL WHERE id = ? AND status = ?";
      try {
          int rowsAffected = template.update(sql,
                  Status.AVAILABLE.toString(),
                  itemId,
                  Status.RESERVED.toString());

          if (rowsAffected > 0) {
               return true;
          } else {
              RepositoryLogger.logOperation("cancel reservation",
                  "Failed to cancel reservation for item with ID " + itemId + ": item may not be reserved");
              return false;
          }
      } catch (Exception e) {
          RepositoryLogger.logOperationError("cancel reservation",
              itemId, "Database error: " + e.getMessage());
          throw new RepositoryException("Error canceling reservation: " + e.getMessage());
      }
  }
}

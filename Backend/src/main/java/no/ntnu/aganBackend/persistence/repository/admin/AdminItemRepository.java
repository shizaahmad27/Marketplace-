package no.ntnu.aganBackend.persistence.repository.admin;

import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * <h3>AdminItem Repository</h3>
 *
 * <p>A repository class for managing item actions that admin users have access to.
 * This includes operations such as deleting items from the database.</p>
 *
 * @see no.ntnu.aganBackend.model.entity.item.Item
 * @see no.ntnu.aganBackend.persistence.repository.user.UserRepository
 * @see org.springframework.stereotype.Repository
 * @see org.springframework.jdbc.core.JdbcTemplate
 */
@Repository
public class AdminItemRepository {

  /**
   * JdbcTemplate instance for executing SQL queries.
   */
  @Autowired
  private JdbcTemplate template;


  /**
   * Deletes an item from the database.
   *
   * @param id The ID of the item to be deleted.
   * @return True if the item was deleted, false otherwise.
   * @throws IllegalArgumentException if id is null
   * @throws DataIntegrityViolationException if item has dependent records
   * @throws DataAccessException for other database errors
   */
  public Boolean deleteItemById(Long id) {
      if (id == null) {
          RepositoryLogger.logInvalidParameter("item ID cannot be null");
          throw new IllegalArgumentException("Item ID cannot be null");
      }

      String sql = "DELETE FROM items WHERE id = ?";
      try {
          int rowsAffected = template.update(sql, id);
          if (rowsAffected == 0) {
              RepositoryLogger.logEntityNotFound("item", id);
              return false;
          }
          RepositoryLogger.logEntityDeletion("item", id);
          return true;
      } catch (DataIntegrityViolationException e) {
          RepositoryLogger.logOperationError("delete item", id, "Item has dependent records: " + e.getMessage());
          throw e;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("delete item", id, e.getMessage());
          throw e;
      }
  }
}

package no.ntnu.aganBackend.persistence.repository.admin;

import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The repository class that manages item functions that admin users have access to.
 */
@Repository
public class AdminItemRepository {
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
  @Autowired
  private JdbcTemplate template;

  /**
   * Deletes an item from the database.
   *
   * @param id The ID of the item to be deleted.
   * @return True if the item was deleted, false otherwise.
   */
  public Boolean deleteItemById(Long id) {
    String sql = "DELETE FROM items WHERE id = ?";

    try {
      int rowsAffected = template.update(sql, id);
      logger.info("Item with id {} is deleted!", id);
      return rowsAffected > 0;
    } catch (Exception e) {
      logger.error("Could not delete item with id: {}", id);
      return false;
    }
  }
}

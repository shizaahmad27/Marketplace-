package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.Status;
import no.ntnu.aganBackend.persistence.repository.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.LocationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReservedItemRepository {

  private static final Logger logger = LoggerFactory.getLogger(ItemRepository.class);

  @Autowired
  private JdbcTemplate template;

  @Autowired
  private LocationRepository locationRepository;

  @Autowired
  private CategoryRepository categoryRepository;

  /**
   * Reserve an item for a user
   *
   * @param itemId the item id
   * @param userId the user id who wants to reserve
   * @return true if successful, false otherwise
   */
  public boolean reserveItem(Long itemId, Long userId) {
    String sql =
            "UPDATE items SET status = ?, buyer_id = ? WHERE id = ? AND status = ?;";

    try {
      int rowsAffected = template.update(sql,
              Status.RESERVED.toString(),
              userId,
              itemId,
              Status.AVAILABLE.toString());

      if (rowsAffected > 0) {
        logger.info("Item with ID {} reserved by user {}", itemId, userId);
        return true;
      } else {
        logger.warn("Failed to reserve item with ID {}: item may not be available", itemId);
        return false;
      }
    } catch (Exception e) {
      logger.error("Failed to reserve item with ID {}: {}", itemId, e.getMessage());
      return false;
    }
  }

  /**
   * Cancel reservation for an item
   *
   * @param itemId the item id
   * @return true if successful, false otherwise
   */
  public boolean cancelReservation(Long itemId) {
    String sql =
            "UPDATE items SET status = ?, buyer_id = NULL WHERE id = ? AND status = ? ";
//            "AND (archived = FALSE OR archived IS NULL)";
    try {
      int rowsAffected = template.update(sql,
              Status.AVAILABLE.toString(),
              itemId,
              Status.RESERVED.toString());

      if (rowsAffected > 0) {
        logger.info("Reservation cancelled for item with ID {}", itemId);
        return true;
      } else {
        logger.warn("Failed to cancel reservation for item with ID {}: item may not be reserved",
                itemId);
        return false;
      }
    } catch (Exception e) {
      logger.error("Failed to cancel reservation for item with ID {}: {}", itemId, e.getMessage());
      return false;
    }
  }
}

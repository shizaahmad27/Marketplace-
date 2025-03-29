package no.ntnu.aganBackend.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.model.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The type Item repository.
 */
@Repository
public class ItemRepository {
  private static final Logger logger = LoggerFactory.getLogger(ItemRepository.class);

  @Autowired
  private JdbcTemplate template;

  @Autowired
  private LocationRepository locationRepository;

  @Autowired
  private CategoryRepository categoryRepository;

  @Autowired
  private UserRepository userRepository;

  /**
   * Gets all items.
   *
   * @return the all items
   */
  public List<Item> getAllItems() {
    String sql = "SELECT * FROM items";
    return returnItemsByList(template.queryForList(sql));
  }

  private List<Item> returnItemsByList(List<Map<String, Object>> rows) {
    List<Item> items = new ArrayList<>();

    for (Map<String, Object> row : rows) {
      Item item = new Item(
          Long.parseLong(String.valueOf(row.get("id"))),
          String.valueOf(row.get("name")),
          String.valueOf(row.get("brief_description")),
          String.valueOf(row.get("detailed_description")),
          Double.parseDouble(String.valueOf(row.get("price"))),
          categoryRepository.findCategoryById(
              Long.parseLong(String.valueOf(row.get("category_id")))),
          locationRepository.findLocationById(
              Long.parseLong(String.valueOf(row.get("location_id")))),
          userRepository.findUserById(Long.parseLong(String.valueOf(row.get("seller_id")))),
          row.get("buyer_id") != null ?
              userRepository.findUserById(Long.parseLong(String.valueOf(row.get("buyer_id")))) :
              null
      );

      // Set status - default to AVAILABLE if null in database
      if (row.get("status") != null) {
        item.setStatus(Status.valueOf(String.valueOf(row.get("status"))));
      } else {
        item.setStatus(Status.AVAILABLE);
      }

      items.add(item);
    }
    return items;
  }

  /**
   * Delete item by id boolean.
   *
   * @param itemId the item id
   * @return the boolean
   */
  public boolean deleteItemById(Long itemId) {
    String sql = "DELETE FROM items WHERE id = ?";
    int rowsAffected = template.update(sql, itemId);
    return rowsAffected > 0;
  }

  /**
   * Updates an item with the provided information, keeping existing values for fields not specified.
   *
   * @param item the item with fields to update
   * @return true if the update was successful, false otherwise
   */
  public boolean updateItem(Item item) {
    try {
      // Get existing item data
      String selectSql = "SELECT * FROM items WHERE id = ?";
      Map<String, Object> existingItemData = template.queryForMap(selectSql, item.getId());

      // Prepare update parameters: use new values if set, otherwise existing values
      String name = item.getName() != null ? item.getName() : (String) existingItemData.get("name");
      String briefDesc = item.getBriefDescription() != null ? item.getBriefDescription() :
          (String) existingItemData.get("brief_description");
      String fullDesc = item.getFullDescription() != null ? item.getFullDescription() :
          (String) existingItemData.get("detailed_description");
      Double price =
          item.getPrice() != null ? item.getPrice() : (Double) existingItemData.get("price");

      // Handle status with default to existing value
      Status status = item.getStatus() != null ? item.getStatus() :
          (existingItemData.get("status") != null ?
              Status.valueOf((String) existingItemData.get("status")) :
              Status.AVAILABLE);

      Long categoryId = (item.getCategory() != null && item.getCategory().getId() != null) ?
          item.getCategory().getId() : ((Number) existingItemData.get("category_id")).longValue();

      Long locationId = (item.getLocation() != null && item.getLocation().getId() != null) ?
          item.getLocation().getId() : ((Number) existingItemData.get("location_id")).longValue();

      Long sellerId = (item.getSeller() != null && item.getSeller().getId() != null) ?
          item.getSeller().getId() : ((Number) existingItemData.get("seller_id")).longValue();

      Long buyerId = (item.getBuyer() != null && item.getBuyer().getId() != null) ?
          item.getBuyer().getId() : (existingItemData.get("buyer_id") != null ?
          ((Number) existingItemData.get("buyer_id")).longValue() : null);

      // Execute update with merged data
      String updateSql =
          "UPDATE items SET name = ?, brief_description = ?, full_description = ?, price = ?, " +
              "status = ?, category_id = ?, location_id = ?, seller_id = ?, buyer_id = ? WHERE id = ?";

      int rowsAffected = template.update(updateSql,
          name, briefDesc, fullDesc, price, status.toString(),
          categoryId, locationId, sellerId, buyerId, item.getId());

      logger.info("Updated item with ID: {}", item.getId());
      return rowsAffected > 0;
    } catch (Exception e) {
      logger.error("Failed to update item with ID {}: {}", item.getId(), e.getMessage());
      return false;
    }
  }

  /**
   * Add item boolean.
   *
   * @param item the item
   * @return the boolean
   */
  public boolean addItem(Item item) {
    try {
      // Get the next available ID
      Long nextId = getNextItemId();

      // Set status to AVAILABLE if not already set
      Status status = item.getStatus() != null ? item.getStatus() : Status.AVAILABLE;

      String sql =
          "INSERT INTO items (id, name, brief_description, full_description, price, status, " +
              "category_id, location_id, seller_id, buyer_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

      int rowsAffected = template.update(sql,
          nextId,  // Use the next available ID
          item.getName(),
          item.getBriefDescription(),
          item.getFullDescription(),
          item.getPrice(),
          status.toString(),
          item.getCategory().getId(),
          item.getLocation().getId(),
          item.getSeller().getId(),
          item.getBuyer() != null ? item.getBuyer().getId() : null
      );

      // Set the generated ID back to the item object
      item.setId(nextId);

      return rowsAffected > 0;
    } catch (Exception e) {
      logger.error("Failed to add item: {}", e.getMessage());
      return false;
    }
  }

  private Long getNextItemId() {
    try {
      Long maxId = template.queryForObject("SELECT MAX(id) FROM items", Long.class);
      return (maxId != null) ? maxId + 1 : 1L;
    } catch (Exception e) {
      logger.error("Failed to get next item ID: {}", e.getMessage());
      return 1L;
    }
  }

  /**
   * Reserve an item for a user
   *
   * @param itemId the item id
   * @param userId the user id who wants to reserve
   * @return true if successful, false otherwise
   */
  public boolean reserveItem(Long itemId, Long userId) {
    String sql = "UPDATE items SET status = ?, buyer_id = ? WHERE id = ? AND status = ?";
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
   * Mark item as sold
   *
   * @param itemId  the item id
   * @param buyerId the buyer id
   * @return true if successful, false otherwise
   */
  public boolean markItemAsSold(Long itemId, Long buyerId) {
    String sql =
        "UPDATE items SET status = ?, buyer_id = ? WHERE id = ? AND (status = ? OR status = ?)";
    try {
      int rowsAffected = template.update(sql,
          Status.SOLD.toString(),
          buyerId,
          itemId,
          Status.AVAILABLE.toString(),
          Status.RESERVED.toString());

      if (rowsAffected > 0) {
        logger.info("Item with ID {} marked as sold to user {}", itemId, buyerId);
        return true;
      } else {
        logger.warn("Failed to mark item with ID {} as sold: item may not be available or reserved",
            itemId);
        return false;
      }
    } catch (Exception e) {
      logger.error("Failed to mark item with ID {} as sold: {}", itemId, e.getMessage());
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
    String sql = "UPDATE items SET status = ?, buyer_id = NULL WHERE id = ? AND status = ?";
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

  /**
   * Get items by category
   *
   * @param categoryId the category id to filter by
   * @return list of items within the specified category
   */
  public List<Item> getItemsByCategory(Long categoryId) {
    String sql = "SELECT * FROM items WHERE category_id = ?";
    return returnItemsByList(template.queryForList(sql, categoryId));
  }

  /**
   * Get items by location, filter by a location radius.
   * Using Haversine formula to calculate distance between two points on the Earth.
   *
   * @param location the location id to filter by
   * @param radiusKM the radius in kilometers to search within
   * @return list of items within the specified radius of the location
   */
  public List<Item> getItemsByLocation(Location location, int radiusKM) {
    String sql = """
            SELECT i.* FROM items i
            JOIN location l1 ON i.location_id = l1.id
            JOIN location l2 ON l2.id = ?
            WHERE (
                6371 * acos(
                    cos(radians(l2.latitude)) * cos(radians(l1.latitude)) *
                    cos(radians(l1.longitude) - radians(l2.longitude)) +
                    sin(radians(l2.latitude)) * sin(radians(l1.latitude))
                )
            ) <= ?
        """;
    try {
      int rowsAffected = template.update(sql, location.getId(), radiusKM);
      if (rowsAffected == 0) {
        return null;
      }
      return returnItemsByList(template.queryForList(sql, location.getId(), radiusKM));
    } catch (Exception e) {
      logger.error("Failed to get items by location: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Get items by status
   *
   * @param status the status to filter by
   * @return list of items with the specified status
   */
  public List<Item> getItemsByStatus(Status status) {
    String sql = "SELECT * FROM items WHERE status = ?";
    return returnItemsByList(template.queryForList(sql, status.toString()));
  }
}
package no.ntnu.aganBackend.persistence.repository;

import jakarta.transaction.Transactional;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.model.Status;
import no.ntnu.aganBackend.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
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


  /**
   * Gets all items that are not archived.
   *
   * @return the all non-archived items
   */
  public List<Item> getAllItems() {
    String sql = "SELECT * FROM items ";
//    WHERE archived = FALSE OR archived IS NULL";
    return returnItemsByList(template.queryForList(sql));
  }

  @Autowired
  private UserRepository userRepository;

  /**
   * Gets all items including archived ones.
   *
   * @return all items regardless of archive status
   */
  public List<Item> getAllItemsIncludingArchived() {
    String sql = "SELECT * FROM items";
    return returnItemsByList(template.queryForList(sql));
  }

  private List<Item> returnItemsByList(List<Map<String, Object>> rows) {
    List<Item> items = new ArrayList<>();

    for (Map<String, Object> row : rows) {
      Item item = returnItemByMap(row);
      items.add(item);
    }
    return items;
  }

  /**
   * Buy item boolean.
   *
   * @return the boolean
   */
  public boolean buyItem(Long itemId, Long buyerId) {
    logger.info("Buying item with id: {}", itemId);
    String sql = "UPDATE items SET status = ?, buyer_id = ? WHERE id = ?";
    int rowsAffected =
        template.update(sql, Status.SOLD.toString(), buyerId, itemId);
    return rowsAffected > 0;
  }

  public Item findItemById(Long itemId) {
    String sql = "SELECT * FROM items WHERE id = ?";
    List<Map<String, Object>> results = template.queryForList(sql, itemId);

    if (results.isEmpty()) {
      return null;
    }

    return returnItemByMap(results.getFirst());
  }

  /**
   * Delete item by id boolean.
   *
   * @param itemId the item id
   * @return the boolean
   */
  @Transactional
  public boolean deleteItemAndChildRecords(Long itemId) {
    // Delete child records first
    String deleteBookmarksSql = "DELETE FROM bookmarks WHERE item_id = ?";
    int bookmarksDeleted = template.update(deleteBookmarksSql, itemId);


    //images
    String deleteImagesSql = "DELETE FROM images WHERE item_id = ?";
    int imagesDeleted = template.update(deleteImagesSql, itemId);


    // Optionally, log or handle the number of deleted bookmarks
    logger.info("Deleted {} bookmarks for item ID: {}", bookmarksDeleted, itemId);
    logger.info("Deleted {} images for item ID: {}", imagesDeleted, itemId);


    // Now delete the item itself
    String deleteItemSql = "DELETE FROM items WHERE id = ?";
    int itemDeleted = template.update(deleteItemSql, itemId);

    return itemDeleted > 0;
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


      Long categoryId = (item.getCategory() != null && item.getCategory().getId() != null) ?
          item.getCategory().getId() : ((Number) existingItemData.get("category_id")).longValue();

      Long locationId = (item.getLocation() != null && item.getLocation().getId() != null) ?
          item.getLocation().getId() : ((Number) existingItemData.get("location_id")).longValue();

      Long sellerId = (item.getSeller() != null && item.getSeller().getId() != null) ?
          item.getSeller().getId() : ((Number) existingItemData.get("seller_id")).longValue();

      Long buyerId = (item.getBuyer() != null && item.getBuyer().getId() != null) ?
          item.getBuyer().getId() : (existingItemData.get("buyer_id") != null ?
          ((Number) existingItemData.get("buyer_id")).longValue() : null);

      // Keep archived values as they were unless explicitly changed
      boolean archived = item.isArchived();
      Timestamp archivedDate = item.getArchivedDate();

      if (!archived && existingItemData.get("archived") != null) {
        archived = (Boolean) existingItemData.get("archived");
      }

      if (archivedDate == null && existingItemData.get("archived_date") != null) {
        archivedDate = (Timestamp) existingItemData.get("archived_date");
      }

      // Execute update with merged data
      String updateSql =
          "UPDATE items SET name = ?, brief_description = ?, full_description = ?, price = ?, " +
              "category_id = ?, location_id = ?, seller_id = ?, buyer_id = ? " +
              "WHERE id = ?";
//              "archived = ?, archived_date = ? WHERE id = ?";

      int rowsAffected = template.update(updateSql,
          name, briefDesc, fullDesc, price,
          categoryId, locationId, sellerId, buyerId,
          item.getId());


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
  public Long addItem(Item item) {
    logger.info("name: " + item.getName());
    logger.info("brieaf desc: " + item.getBriefDescription());
    logger.info("full desc" + item.getFullDescription());
    logger.info("price: " + String.valueOf(item.getPrice()));
    logger.info("location: " + String.valueOf(item.getLocation().getId()));
    logger.info("category: " + String.valueOf(item.getCategory().getId()));
    logger.info("seller" + String.valueOf(item.getSeller().getId()));
    logger.info("status" + item.getStatus().toString());
    logger.info("archived" + String.valueOf(item.isArchived()));
    logger.info("archived date" + String.valueOf(item.getArchivedDate()));


    logger.info("Repository: adding item to database");
    String sql =
        "INSERT INTO items (name, brief_description, full_description, price, location_id, category_id, seller_id, status, archived, archived_date)" +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?,?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, item.getName());
        ps.setString(2, item.getBriefDescription());
        ps.setString(3, item.getFullDescription());
        ps.setDouble(4, item.getPrice());
        ps.setLong(5, item.getLocation().getId());
        ps.setLong(6, item.getCategory().getId());
        ps.setLong(7, item.getSeller().getId());
        ps.setString(8, item.getStatus().toString());
        ps.setBoolean(9, item.isArchived());
        ps.setTimestamp(10, item.getArchivedDate());


        return ps;
      }, keyHolder);

      logger.info("Item added with ID: {}", keyHolder.getKey());

      Number key = keyHolder.getKey();
      return key.longValue();
    } catch (
        Exception e) {
      logger.error("Failed to add item: {}", e.getMessage());
      return null;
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
   * Mark item as sold
   *
   * @param itemId  the item id
   * @param buyerId the buyer id
   * @return true if successful, false otherwise
   */
  public boolean markItemAsSold(Long itemId, Long buyerId) {
    String sql =
        "UPDATE items SET status = ?, buyer_id = ? WHERE id = ? AND (status = ? OR status = ?) ";
//            "AND (archived = FALSE OR archived IS NULL)";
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

  /**
   * Get items by category
   *
   * @param categoryId the category id to filter by
   * @return list of items within the specified category
   */
  public List<Item> getItemsByCategory(Long categoryId) {
    String sql =
        "SELECT * FROM items WHERE category_id = ? ";
//            "AND (archived = FALSE OR archived IS NULL)";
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
//  public List<Item> getItemsByLocation(Location location, int radiusKM) {
//    String sql = """
//            SELECT i.* FROM items i
//            JOIN location l1 ON i.location_id = l1.id
//            JOIN location l2 ON l2.id = ?
//            WHERE (
//                6371 * acos(
//                    cos(radians(l2.latitude)) * cos(radians(l1.latitude)) *
//                    cos(radians(l1.longitude) - radians(l2.longitude)) +
//                    sin(radians(l2.latitude)) * sin(radians(l1.latitude))
//                )
//            ) <= ? AND (i.archived = FALSE OR i.archived IS NULL)
//        """;
//    try {
//      return returnItemsByList(template.queryForList(sql, location.getId(), radiusKM));
//    } catch (Exception e) {
//      logger.error("Failed to get items by location: {}", e.getMessage());
//      return Collections.emptyList();
//    }
//  }

  /**
   * Get items by status
   *
   * @param status the status to filter by
   * @return list of items with the specified status
   */
  public List<Item> getItemsByStatus(Status status) {
    String sql = "SELECT * FROM items WHERE status = ? ";
//        "AND (archived = FALSE OR archived IS NULL)";
    return returnItemsByList(template.queryForList(sql, status.toString()));
  }

  /**
   * Finds an item in the database matching the given ID.
   *
   * @param id the ID of the Item to be found.
   * @return the Item entity, or null if not found.
   */
  public Item getItemById(long id) {
    String sql = "SELECT * FROM items WHERE id = ?";
    try {
      List<Map<String, Object>> result = template.queryForList(sql, id);

      if (result.isEmpty()) {
        logger.info("No item found with id: {}", id);
        return null;
      }

      logger.info("Item with id {} is retrieved!", id);
      return returnItemByMap(result.getFirst());
    } catch (Exception e) {
      logger.error("Could not find item with id: {}", id, e);
      return null;
    }
  }

  /**
   * Finds all non-archived items in the database belonging to a specific seller.
   *
   * @param sellerId the ID of the seller.
   * @return a list of non-archived Item entities, or an empty list if none found.
   */
  public List<Item> findItemsBySellerId(Long sellerId) {
    String sql =
        "SELECT * FROM items WHERE seller_id = ?";
//            " AND (archived = FALSE OR archived IS NULL)";
    try {
      List<Map<String, Object>> results = template.queryForList(sql, sellerId);

      List<Item> items = new ArrayList<>();
      for (Map<String, Object> row : results) {
        items.add(returnItemByMap(row));
      }

      logger.info("Found {} items for seller with id {}", items.size(), sellerId);
      return items;
    } catch (Exception e) {
      logger.error("Could not find items for seller with id: {}", sellerId, e);
      return new ArrayList<>();
    }
  }

  /**
   * Finds all items in the database belonging to a specific seller, including archived ones.
   *
   * @param sellerId the ID of the seller.
   * @return a list of all Item entities, or an empty list if none found.
   */
  public List<Item> findAllItemsBySellerId(Long sellerId) {
    String sql = "SELECT * FROM items WHERE seller_id = ?";
    try {
      List<Map<String, Object>> results = template.queryForList(sql, sellerId);

      List<Item> items = new ArrayList<>();
      for (Map<String, Object> row : results) {
        items.add(returnItemByMap(row));
      }

      logger.info("Found {} total items (including archived) for seller with id {}", items.size(),
          sellerId);
      return items;
    } catch (Exception e) {
      logger.error("Could not find items for seller with id: {}", sellerId, e);
      return new ArrayList<>();
    }
  }

  /**
   * Translates a map to an Item entity.
   * Method made public because it is needed in extracted archive class.
   *
   * @param itemMap the map containing item data
   * @return Item the item described in the map
   */
  public Item returnItemByMap(Map<String, Object> itemMap) {
    Item item = new Item();
    item.setId(((Number) itemMap.get("id")).longValue());
    item.setName(itemMap.get("name") != null ? itemMap.get("name").toString() : null);
    item.setBriefDescription(itemMap.get("brief_description") != null ?
        itemMap.get("brief_description").toString() : null);
    item.setFullDescription(itemMap.get("full_description") != null ?
        itemMap.get("full_description").toString() : null);
    item.setPrice(
        itemMap.get("price") != null ? ((Number) itemMap.get("price")).doubleValue() : null);

    if (itemMap.get("status") != null) {
      item.setStatus(Status.valueOf(itemMap.get("status").toString()));
    }

    if (itemMap.get("category_id") != null) {
      Category category = categoryRepository.findCategoryById(
          ((Number) itemMap.get("category_id")).longValue());
      item.setCategory(category);
    }

    if (itemMap.get("location_id") != null) {
      Location location = locationRepository.findLocationById(
          ((Number) itemMap.get("location_id")).longValue());
      item.setLocation(location);
    }

    if (itemMap.get("seller_id") != null) {
      User seller = userRepository.findUserById(
          ((Number) itemMap.get("seller_id")).longValue());
      item.setSeller(seller);
    }

    if (itemMap.get("buyer_id") != null) {
      User buyer = userRepository.findUserById(
          ((Number) itemMap.get("buyer_id")).longValue());
      item.setBuyer(buyer);
    }

    if (itemMap.get("archived") != null) {
      item.setArchived((Boolean) itemMap.get("archived"));
    }

    // Fix for the LocalDateTime to Timestamp conversion issue
    if (itemMap.get("archived_date") != null) {
      if (itemMap.get("archived_date") instanceof java.time.LocalDateTime) {
        // Convert LocalDateTime to Timestamp
        java.time.LocalDateTime localDateTime =
            (java.time.LocalDateTime) itemMap.get("archived_date");
        item.setArchivedDate(java.sql.Timestamp.valueOf(localDateTime));
      } else if (itemMap.get("archived_date") instanceof java.sql.Timestamp) {
        // Directly set Timestamp
        item.setArchivedDate((java.sql.Timestamp) itemMap.get("archived_date"));
      } else {
        // Log unexpected type
        logger.warn("Unexpected type for archived_date: {}",
            itemMap.get("archived_date").getClass().getName());
      }
    }

    return item;
  }

  /**
   * Find items by description match.
   *
   * @param searchTerm the search term
   * @return the list of matching items as maps
   */
  public List<Map<String, Object>> findItemsByDescriptionMatch(String searchTerm) {
    String sql =
        "SELECT * FROM items WHERE (full_description LIKE ? OR brief_description LIKE ?) AND (archived = FALSE AND status = 'AVAILABLE') ";
    String wildcardTerm = "%" + searchTerm + "%";

    try {
      List<Map<String, Object>> results = template.queryForList(sql, wildcardTerm, wildcardTerm);
      logger.info("Found {} items matching search term: {}", results.size(), searchTerm);
      return results;
    } catch (Exception e) {
      logger.error("Error searching for items with term: {}", searchTerm, e);
      return new ArrayList<>();
    }
  }

  public List<Map<String, Object>> findItemsByNameMatch(String searchTerm) {
    String sql =
        "SELECT * FROM items WHERE name LIKE ? AND (archived = FALSE AND status = 'AVAILABLE')";
    String wildcardTerm = "%" + searchTerm + "%";

    try {
      List<Map<String, Object>> results =
          template.queryForList(sql, wildcardTerm);  // Only one parameter
      logger.info("Found {} items matching name term: {}", results.size(), searchTerm);
      return results;
    } catch (Exception e) {
      logger.error("Error searching for items with name term: {}", searchTerm, e);
      return new ArrayList<>();
    }
  }

  public List<Map<String, Object>> findItemsByCategoryMatch(String searchTerm) {
    String sql =
        "SELECT i.* FROM items i " +
            "JOIN categories c ON i.category_id = c.id " +
            "WHERE c.name LIKE ? AND (i.archived = FALSE AND i.status = 'AVAILABLE' ); ";

    String wildcardTerm = "%" + searchTerm + "%";

    try {
      List<Map<String, Object>> results = template.queryForList(sql, wildcardTerm);
      logger.info("Found {} items matching category term: {}", results.size(), searchTerm);
      return results;
    } catch (Exception e) {
      logger.error("Error searching for items with category term: {}", searchTerm, e);
      return new ArrayList<>();
    }
  }


  /**
   * Gets items by executing a custom SQL query with parameters.
   *
   * @param sql    the SQL query to execute
   * @param params the query parameters
   * @return list of items matching the query
   */

  public List<Item> getItemsByQuery(String sql, Object... params) {
    try {
      List<Map<String, Object>> results = template.queryForList(sql, params);
      List<Item> items = new ArrayList<>();

      for (Map<String, Object> result : results) {
        items.add(returnItemByMap(result));
      }

      return items;
    } catch (Exception e) {
      logger.error("Error executing custom item query: {}", e.getMessage());
      return Collections.emptyList();
    }
  }
}
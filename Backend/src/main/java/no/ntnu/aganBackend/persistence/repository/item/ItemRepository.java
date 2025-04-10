package no.ntnu.aganBackend.persistence.repository.item;

import jakarta.transaction.Transactional;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.item.Location;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;


/**
 * <h3> Item Repository </h3>
 *
 * <p> The {@code ItemRepository} class handles all
 * database operations related to the Item entity. </p>
 * Responibility: Provide item related database operations.
 *
 * @see Item
 * @see Location
 * @see Category
 * @see User
 * @see Status
 * @see UserRepository
 * @see CategoryRepository
 * @see LocationRepository
 * @see JdbcTemplate
 * @see no.ntnu.aganBackend.service.item.ItemService
 */
@Repository
public class ItemRepository {

  /**
   * JdbcTemplate for executing SQL queries
   */

  @Autowired
  private JdbcTemplate template;

  /**
   * Location repository for location-related operations
   */

  @Autowired
  private LocationRepository locationRepository;

  /**
   * Category repository for category-related operations
   */

  @Autowired
  private CategoryRepository categoryRepository;

  /**
   * User repository for user-related operations
   */

  @Autowired
  private UserRepository userRepository;


  /**
   * A {@code RowMapper} for mapping SQL result sets to Item objects.
   * This is used to convert the result set from the database.
   * It takes a ResultSet and a row number as input and returns an Item object.
   */

  private final RowMapper<Item> itemRowMapper = (rs, rowNum) -> {
    Item item = new Item();
    item.setId(rs.getLong("id"));
    item.setName(rs.getString("name"));
    item.setBriefDescription(rs.getString("brief_description"));
    item.setFullDescription(rs.getString("full_description"));
    item.setPrice(rs.getObject("price") != null ? rs.getDouble("price") : null);

    String status = rs.getString("status");
    if (status != null) {
      item.setStatus(Status.valueOf(status));
    }

    Long categoryId = rs.getObject("category_id") != null ? rs.getLong("category_id") : null;
    if (categoryId != null) {
      item.setCategory(categoryRepository.findCategoryById(categoryId));
    }

    Long locationId = rs.getObject("location_id") != null ? rs.getLong("location_id") : null;
    if (locationId != null) {
      try {
        item.setLocation(locationRepository.findLocationById(locationId));
      } catch (RepositoryException e) {
        RepositoryLogger.logItemRetrievalError(locationId, e.getMessage());
        item.setLocation(null);
      }
    }

    Long sellerId = rs.getObject("seller_id") != null ? rs.getLong("seller_id") : null;
    if (sellerId != null) {
      item.setSeller(userRepository.findUserById(sellerId));
    }

    Long buyerId = rs.getObject("buyer_id") != null ? rs.getLong("buyer_id") : null;
    if (buyerId != null) {
      item.setBuyer(userRepository.findUserById(buyerId));
    }

    item.setArchived(rs.getBoolean("archived"));

    Timestamp archivedDate = rs.getTimestamp("archived_date");
    if (archivedDate != null) {
      item.setArchivedDate(archivedDate);
    }

    return item;
  };


  /**
   * Returns a list of items based on the provided SQL query.
   *
   * @return a list of items
   */

  public List<Item> getAllItems() {
    try {
      String sql = "SELECT * FROM items";
      return template.query(sql, itemRowMapper);
    } catch (DataAccessException e) {
      RepositoryLogger.logItemRetrievalError(0L, e.getMessage());
      return new ArrayList<>();
    }
  }

  /**
   * Gets all items associated with a specific user ID.
   * This includes items where the user is either the seller or the buyer, independent of status.
   *
   * @param userId the user ID to filter items by
   * @return a list of items associated with the user
   */
  // TODO: Write test
  public List<Item> getItemsByUserId(Long userId) {
    try {
      String sql = "SELECT * FROM items WHERE seller_id = ? OR buyer_id = ?";
      return template.query(sql, itemRowMapper, userId, userId);
    } catch (DataAccessException e) {
      RepositoryLogger.logItemRetrievalError(userId, e.getMessage());
      return new ArrayList<>();
    }
  }

  /**
   * Marks an item as sold and assigns it to a buyer.
   * It throws an exception if the item is not found or if the update fails explicitly.
   *
   * @param itemId  the ID of the item to be purchased
   * @param buyerId the ID of the user buying the item
   * @return true if the item was successfully updated, false if no rows were affected
   */
  public boolean buyItem(Long itemId, Long buyerId) {
    String sql = "UPDATE items SET status = ?, buyer_id = ? WHERE id = ?";
    int rowsAffected = template.update(sql, Status.SOLD.toString(), buyerId, itemId);
    RepositoryLogger.logItemPurchase(itemId, buyerId, rowsAffected);
    return rowsAffected > 0;
  }

  /**
   * Deletes an item. Ensures foreign keys are handled by deleting related records in bookmarks and images first.
   * Has @Transactional annotation to ensure that all operations are executed in a single transaction.
   *
   * @param itemId the ID of the item to delete
   * @return true if the item was successfully deleted, false if no item was found
   */

  @Transactional
  public boolean deleteItemAndChildRecords(Long itemId) {
    int[] relatedRecordsDeleted = deleteRelatedRecords(itemId);

    String deleteItemSql = "DELETE FROM items WHERE id = ?";
    int itemDeleted = template.update(deleteItemSql, itemId);

    RepositoryLogger.logItemDeletion(itemId, relatedRecordsDeleted[0], relatedRecordsDeleted[1],
        itemDeleted);

    return itemDeleted > 0;
  }

  /**
   * Deletes all related records (bookmarks and images) for an item
   *
   * @param itemId the ID of the item
   * @return an array with [bookmarksDeleted, imagesDeleted]
   */
  private int[] deleteRelatedRecords(Long itemId) {
    String deleteBookmarksSql = "DELETE FROM bookmarks WHERE item_id = ?";
    int bookmarksDeleted = template.update(deleteBookmarksSql, itemId);

    String deleteImagesSql = "DELETE FROM images WHERE item_id = ?";
    int imagesDeleted = template.update(deleteImagesSql, itemId);

    return new int[] {bookmarksDeleted, imagesDeleted};
  }

  /**
   * Updates an item with the provided information, keeping existing values for fields not specified.
   *
   * @param item the item with fields to update
   * @return true if the update was successful
   * @throws NotFoundException if the item does not exist
   */
  public boolean updateItem(Item item) throws NotFoundException {
    try {
      Map<String, Object> existingItemData = getExistingItemData(item.getId());
      Object[] mergedData = mergeItemData(item, existingItemData);

      String updateSql =
          "UPDATE items SET name = ?, brief_description = ?, full_description = ?, price = ?, " +
              "category_id = ?, location_id = ?, seller_id = ?, buyer_id = ? " +
              "WHERE id = ?";

      int rowsAffected = template.update(updateSql, mergedData);

      RepositoryLogger.logItemUpdate(item.getId(), rowsAffected);
      return rowsAffected > 0;
    } catch (EmptyResultDataAccessException e) {
      throw new NotFoundException("Item with ID " + item.getId() + " not found");
    } catch (DataAccessException e) {
      RepositoryLogger.logItemUpdateError(item.getId(), e.getMessage());
      return false;
    }
  }

  /**
   * Retrieves existing item data from the database
   *
   * @param itemId the ID of the item
   * @return map containing the item's current data
   */
  private Map<String, Object> getExistingItemData(Long itemId) {
    String selectSql = "SELECT * FROM items WHERE id = ?";
    return template.queryForMap(selectSql, itemId);
  }

  /**
   * Merges the new item data with existing data
   *
   * @param item         the item with new data
   * @param existingData the existing data from the database
   * @return array of parameters for the update statement
   */
  private Object[] mergeItemData(Item item, Map<String, Object> existingData) {
    String name = item.getName() != null ? item.getName() : (String) existingData.get("name");
    String briefDesc = item.getBriefDescription() != null ? item.getBriefDescription() :
        (String) existingData.get("brief_description");
    String fullDesc = item.getFullDescription() != null ? item.getFullDescription() :
        (String) existingData.get("detailed_description");
    Double price = item.getPrice() != null ? item.getPrice() : (Double) existingData.get("price");

    long categoryId = (item.getCategory() != null && item.getCategory().getId() != null) ?
        item.getCategory().getId() : ((Number) existingData.get("category_id")).longValue();

    Long locationId = (item.getLocation() != null && item.getLocation().getId() != null) ?
        item.getLocation().getId() : ((Number) existingData.get("location_id")).longValue();

    Long sellerId = (item.getSeller() != null && item.getSeller().getId() != null) ?
        item.getSeller().getId() : ((Number) existingData.get("seller_id")).longValue();

    Long buyerId = (item.getBuyer() != null && item.getBuyer().getId() != null) ?
        item.getBuyer().getId() : (existingData.get("buyer_id") != null ?
        ((Number) existingData.get("buyer_id")).longValue() : null);

    return new Object[] {
        name, briefDesc, fullDesc, price,
        categoryId, locationId, sellerId, buyerId,
        item.getId()
    };
  }

  /**
   * Adds a new item to the database.
   *
   * @param item the item to be added
   * @return the ID of the newly created item, or null if insertion failed
   * @throws DataAccessException if there's a database error
   */
  public Long addItem(Item item) {
    RepositoryLogger.logItemDetails(item);

    KeyHolder keyHolder = new GeneratedKeyHolder();
    String sql =
        "INSERT INTO items (name, brief_description, full_description, price, location_id, " +
            "category_id, seller_id, status, archived, archived_date) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try {
      template.update(connection -> createPreparedStatement(connection, sql, item), keyHolder);

      Number key = keyHolder.getKey();
      Long itemId = key.longValue();

      RepositoryLogger.logItemCreation(itemId);
      return itemId;
    } catch (DataAccessException e) {
      RepositoryLogger.logItemCreationError(item.getName(), e.getMessage());
      return null;
    }
  }

  /**
   * Creates a PreparedStatement for inserting a new item
   *
   * @param connection the database connection
   * @param sql        the SQL insert statement
   * @param item       the item to insert
   * @return the prepared statement
   * @throws java.sql.SQLException if statement preparation fails
   */
  private PreparedStatement createPreparedStatement(java.sql.Connection connection, String sql,
                                                    Item item)
      throws java.sql.SQLException {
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

      RepositoryLogger.logItemPurchase(itemId, buyerId, rowsAffected);
      return rowsAffected > 0;
    } catch (DataAccessException e) {
      RepositoryLogger.logItemUpdateError(itemId, "Failed to mark as sold: " + e.getMessage());
      return false;
    }
  }


  /**
   * Gets items by status
   *
   * @param status the status to filter by
   * @return list of items with the specified status
   * @throws DataAccessException if there's a database error
   */

  public List<Item> getItemsByStatus(Status status) {
    try {
      String sql = "SELECT * FROM items WHERE status = ? AND archived = FALSE";
      return template.query(sql, itemRowMapper, status.toString());
    } catch (DataAccessException e) {
      RepositoryLogger.logItemsByStatusError(status, e.getMessage());
      return new ArrayList<>();
    }
  }

  /**
   * Finds an item in the database matching the given ID.
   *
   * @param id the ID of the Item to be found
   * @return the Item entity
   * @throws NotFoundException   if no item with the given ID exists
   * @throws DataAccessException if a database error occurs
   */
  public Item getItemById(long id) throws NotFoundException {
    String sql = "SELECT * FROM items WHERE id = ?";
    try {
      return template.queryForObject(sql, itemRowMapper, id);
    } catch (EmptyResultDataAccessException e) {
      RepositoryLogger.logItemNotFound(id);
      throw new NotFoundException("No item found with id: " + id);
    } catch (DataAccessException e) {
      RepositoryLogger.logItemRetrievalError(id, e.getMessage());
      throw e;
    }
  }


  /**
   * Find items by description match.
   *
   * @param searchTerm the search term
   * @return the list of matching items as maps
   */

  public List<Map<String, Object>> findItemsByDescriptionMatch(String searchTerm) {
    String sql =
        "SELECT * FROM items WHERE (full_description LIKE ? OR brief_description LIKE ?) " +
            "AND (archived = FALSE AND status = 'AVAILABLE')";
    String wildcardTerm = "%" + searchTerm + "%";
    return executeSearchQuery(sql, "description", searchTerm, wildcardTerm, wildcardTerm);
  }

  /**
   * Find items by name match.
   *
   * @param searchTerm the search term
   * @return the list of matching items as maps
   */
  public List<Map<String, Object>> findItemsByNameMatch(String searchTerm) {
    String sql = "SELECT * FROM items WHERE name LIKE ? " +
        "AND (archived = FALSE AND status = 'AVAILABLE')";
    String wildcardTerm = "%" + searchTerm + "%";
    return executeSearchQuery(sql, "name", searchTerm, wildcardTerm);
  }

  /**
   * Find items by category match.
   *
   * @param searchTerm the search term
   * @return the list of matching items as maps
   */
  public List<Map<String, Object>> findItemsByCategoryMatch(String searchTerm) {
    String sql = "SELECT i.* FROM items i " +
        "JOIN categories c ON i.category_id = c.id " +
        "WHERE c.name LIKE ? AND (i.archived = FALSE AND i.status = 'AVAILABLE')";
    String wildcardTerm = "%" + searchTerm + "%";
    return executeSearchQuery(sql, "category", searchTerm, wildcardTerm);
  }

  /**
   * Execute a search query with proper error handling and logging
   *
   * @param sql        the SQL query to execute
   * @param searchType the type of search (for logging)
   * @param searchTerm the original search term
   * @param params     the parameters for the query
   * @return list of items matching the search criteria
   */
  private List<Map<String, Object>> executeSearchQuery(String sql, String searchType,
                                                       String searchTerm, Object... params) {
    try {
      List<Map<String, Object>> results = template.queryForList(sql, params);
      RepositoryLogger.logSearchResults(results.size(), searchType, searchTerm);
      return results;
    } catch (DataAccessException e) {
      RepositoryLogger.logSearchError(searchType, searchTerm, e.getMessage());
      return new ArrayList<>();
    }
  }

  /**
   * <p>Gets items by executing a custom SQL query with parameters.
   * The method will implicity throw exceptions without
   * having an exception handler because of the template. </p>
   *
   * @param sql    the SQL query to execute
   * @param params the query parameters
   * @return list of items matching the query
   */
  public List<Item> getItemsByQuery(String sql, Object... params) {
    try {
      return template.query(sql, itemRowMapper, params);
    } catch (DataAccessException e) {
      RepositoryLogger.logCustomQueryError(sql, e.getMessage());
      return new ArrayList<>();
    }
  }
}

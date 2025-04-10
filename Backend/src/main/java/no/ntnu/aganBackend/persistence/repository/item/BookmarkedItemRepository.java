package no.ntnu.aganBackend.persistence.repository.item;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import no.ntnu.aganBackend.model.entity.item.Bookmark;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * <h3>Bookmarked Item Repository</h3>
 * Repository for managing item bookmarks.
 * <p>
 * This repository handles operations related to user bookmarks of items,
 * including adding, removing, and finding bookmarks. It provides methods
 * for persisting bookmark data in the database and retrieving bookmark
 * information based on different criteria.
 * </p>
 */
@Repository
public class BookmarkedItemRepository {

  /**
   * JDBC template for database operations.
   * Used to execute SQL queries and update statements for bookmark management.
   */
  @Autowired
  private JdbcTemplate template;

  /**
   * Creates a row mapper for mapping database records to Bookmark objects.
   *
   * @return RowMapper for Bookmark objects
   */
  private RowMapper<Bookmark> createBookmarkRowMapper() {
    return (rs, rowNum) -> {
      Bookmark bookmark = new Bookmark();
      bookmark.setId(rs.getLong("id"));
      bookmark.setUser(createUserWithId(rs.getLong("user_id")));
      bookmark.setItem(createItemWithId(rs.getLong("item_id")));
      return bookmark;
    };
  }

  /**
   * Adds a new bookmark.
   * <p>
   * Creates a bookmark linking a user to an item. If the bookmark already exists,
   * returns the existing bookmark ID without creating a duplicate.
   *
   * @param bookmark the bookmark to add
   * @return the ID of the created or existing bookmark
   * @throws IllegalArgumentException if bookmark or its properties are null
   * @throws RepositoryException      if a database error occurs
   */
  public Long createBookmark(Bookmark bookmark) throws RepositoryException {
    validateBookmark(bookmark);

    Long userId = bookmark.getUser().getId();
    Long itemId = bookmark.getItem().getId();

    try {
      if (isExistingBookmark(userId, itemId)) {
        return bookmark.getId();
      }

      return insertBookmark(userId, itemId);
    } catch (Exception e) {
      RepositoryLogger.logOperationError("add bookmark", userId,
          "Database error: " + e.getMessage());
      throw new RepositoryException("Error adding bookmark: " + e.getMessage());
    }
  }

  /**
   * Validates bookmark object and its properties.
   *
   * @param bookmark bookmark to validate
   * @throws IllegalArgumentException if bookmark or its properties are invalid
   */
  private void validateBookmark(Bookmark bookmark) {
    if (bookmark == null || bookmark.getUser() == null || bookmark.getItem() == null) {
      RepositoryLogger.logInvalidParameter("bookmark or its properties cannot be null");
      throw new IllegalArgumentException("Bookmark and its properties cannot be null");
    }

    if (bookmark.getUser().getId() == null || bookmark.getItem().getId() == null) {
      RepositoryLogger.logInvalidParameter("user ID and item ID cannot be null");
      throw new IllegalArgumentException("User ID and item ID cannot be null");
    }
  }

  /**
   * Finds all bookmarked items for a specific user.
   *
   * @param userId the ID of the user whose bookmarks to retrieve
   * @return a list of items bookmarked by the user
   * @throws RepositoryException if a database error occurs
   */

  public List<Item> findBookmarkedItemsByUserId(Long userId) throws RepositoryException {
    try {
      String sql = "SELECT i.* FROM bookmarks b " +
          "JOIN items i ON b.item_id = i.id " +
          "WHERE b.user_id = ? AND i.status = 'AVAILABLE'";

      return template.query(sql, new Object[] {userId}, (rs, rowNum) -> {
        Item item = new Item();
        item.setId(rs.getLong("id"));
        item.setName(rs.getString("name"));
        item.setBriefDescription(rs.getString("brief_description"));
        item.setFullDescription(rs.getString("full_description"));
        item.setPrice(rs.getDouble("price"));
        item.setStatus(Status.valueOf(rs.getString("status")));
        item.setArchived(rs.getBoolean("archived"));

        if (rs.getTimestamp("archived_date") != null) {
          item.setArchivedDate(
              Timestamp.valueOf(rs.getTimestamp("archived_date").toLocalDateTime()));
        }

        return item;
      });
    } catch (Exception e) {
      RepositoryLogger.logOperationError("find bookmarked items",
          userId, "Database error: " + e.getMessage());
      throw new RepositoryException("Error finding bookmarked items: " + e.getMessage());
    }
  }

  /**
   * Checks if bookmark already exists for given user and item.
   *
   * @param userId ID of the user
   * @param itemId ID of the item
   * @return true if bookmark exists, false otherwise
   */
  private boolean isExistingBookmark(Long userId, Long itemId) throws RepositoryException {
    if (findByUserIdAndItemId(userId, itemId)) {
      RepositoryLogger.logOperation("add bookmark",
          "Bookmark already exists for user " + userId + " and item " + itemId);
      return true;
    }
    return false;
  }

  /**
   * Inserts a new bookmark into the database.
   *
   * @param userId ID of the user
   * @param itemId ID of the item
   * @return ID of the newly created bookmark
   */
  private Long insertBookmark(Long userId, Long itemId) {
    String sql = "INSERT INTO bookmarks (user_id, item_id) VALUES (?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    template.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
      ps.setLong(1, userId);
      ps.setLong(2, itemId);
      return ps;
    }, keyHolder);

    Long bookmarkId = Objects.requireNonNull(keyHolder.getKey()).longValue();
    RepositoryLogger.logOperation("add bookmark",
        "Created bookmark with ID " + bookmarkId + " for user " + userId + " and item " + itemId);
    return bookmarkId;
  }

  /**
   * Removes a bookmark by its ID.
   * <p>
   * Deletes a bookmark from the database based on the provided ID.
   * Returns true if deletion was successful, false if bookmark doesn't exist.
   *
   * @param bookmarkId the ID of the bookmark to remove
   * @return true if bookmark was removed, false if bookmark doesn't exist
   * @throws IllegalArgumentException if bookmarkId is null
   * @throws RepositoryException      if a database error occurs
   */
  public boolean removeBookmark(Long bookmarkId) throws RepositoryException {
    if (bookmarkId == null) {
      RepositoryLogger.logInvalidParameter("bookmarkId cannot be null");
      throw new IllegalArgumentException("Bookmark ID cannot be null");
    }

    try {
      String sql = "DELETE FROM bookmarks WHERE id = ?";
      int rowsAffected = template.update(sql, bookmarkId);

      if (rowsAffected > 0) {
        return true;
      } else {
        RepositoryLogger.logOperation("remove bookmark",
            "No bookmark found with ID " + bookmarkId);
        return false;
      }
    } catch (Exception e) {
      RepositoryLogger.logOperationError("remove bookmark",
          bookmarkId, "Database error: " + e.getMessage());
      throw new RepositoryException("Error removing bookmark: " + e.getMessage());
    }
  }

  /**
   * Finds bookmarks by user ID.
   * <p>
   * Retrieves all bookmarks associated with a specific user from the database.
   *
   * @param userId the ID of the user whose bookmarks to retrieve
   * @return a list of bookmarks belonging to the user
   * @throws IllegalArgumentException if userId is null
   * @throws RepositoryException      if a database error occurs
   */
  public List<Bookmark> findBookmarksByUserId(Long userId) throws RepositoryException {
    if (userId == null) {
      RepositoryLogger.logInvalidParameter("userId cannot be null");
      throw new IllegalArgumentException("User ID cannot be null");
    }

    try {
      String sql = "SELECT * FROM bookmarks WHERE user_id = ?";
      return template.query(sql, new Object[] {userId}, createBookmarkRowMapper());
    } catch (Exception e) {
      RepositoryLogger.logOperationError("find bookmarks",
          userId, "Database error: " + e.getMessage());
      throw new RepositoryException("Error finding bookmarks: " + e.getMessage());
    }
  }

  /**
   * Checks if a bookmark exists for a specific user and item.
   * <p>
   * Queries the database to determine if a bookmark already exists
   * for the given user ID and item ID combination.
   *
   * @param userId the ID of the user
   * @param itemId the ID of the item
   * @return true if bookmark exists, false if it doesn't
   * @throws IllegalArgumentException if userId or itemId is null
   * @throws RepositoryException      if a database error occurs
   */
  public boolean findByUserIdAndItemId(Long userId, Long itemId) throws RepositoryException {
    if (userId == null || itemId == null) {
      RepositoryLogger.logInvalidParameter("userId and itemId cannot be null");
      throw new IllegalArgumentException("User ID and item ID cannot be null");
    }

    try {
      String sql = "SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?";
      Integer count = template.queryForObject(sql, Integer.class, userId, itemId);
      return count != null && count > 0;
    } catch (Exception e) {
      RepositoryLogger.logOperationError("check bookmark existence",
          userId, "Database error: " + e.getMessage());
      throw new RepositoryException("Error checking bookmark existence: " + e.getMessage());
    }
  }

  /**
   * Finds bookmarks by user email.
   * <p>
   * Retrieves all bookmarks associated with a user identified by email.
   *
   * @param email the email address of the user whose bookmarks to retrieve
   * @return a list of bookmarks belonging to the user
   * @throws IllegalArgumentException if email is null or empty
   * @throws RepositoryException      if a database error occurs
   */
  public List<Bookmark> findByUserEmail(String email) throws RepositoryException {
    if (email == null || email.trim().isEmpty()) {
      RepositoryLogger.logInvalidParameter("email cannot be null or empty");
      throw new IllegalArgumentException("Email cannot be null or empty");
    }

    try {
      String sql = "SELECT b.id, b.user_id, b.item_id " +
          "FROM bookmarks b " +
          "JOIN users u ON b.user_id = u.id " +
          "WHERE u.email = ?";
      return template.query(sql, new Object[] {email}, createBookmarkRowMapper());
    } catch (Exception e) {
      RepositoryLogger.logOperationError("find bookmarks by email",
          Long.valueOf(email), "Database error: " + e.getMessage());
      throw new RepositoryException("Error finding bookmarks by email: " + e.getMessage());
    }
  }

  /**
   * Creates a User object with only the ID set.
   *
   * @param userId the user ID
   * @return User object with ID set
   * @throws IllegalArgumentException if userId is null
   */
  public User createUserWithId(Long userId) {
    if (userId == null) {
      RepositoryLogger.logInvalidParameter("userId cannot be null");
      throw new IllegalArgumentException("User ID cannot be null");
    }

    User user = new User();
    user.setId(userId);
    return user;
  }

  /**
   * Creates an Item object with only the ID set.
   *
   * @param itemId the item ID
   * @return Item object with ID set
   * @throws IllegalArgumentException if itemId is null
   */
  private Item createItemWithId(Long itemId) {
    if (itemId == null) {
      RepositoryLogger.logInvalidParameter("itemId cannot be null");
      throw new IllegalArgumentException("Item ID cannot be null");
    }

    Item item = new Item();
    item.setId(itemId);
    return item;
  }
}

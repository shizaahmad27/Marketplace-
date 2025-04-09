package no.ntnu.aganBackend.persistence.repository.item;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;

import no.ntnu.aganBackend.model.Bookmark;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * The type Bookmark repository.
 */
@Repository
public class BookmarkedItemRepository {

  private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkedItemRepository.class);

  @Autowired
  private JdbcTemplate template;


  /**
   * Add bookmark long.
   *
   * @param bookmark the bookmark
   * @return the long
   */

  public Long addBookmark(Bookmark bookmark) {

    if (findByUserIdAndItemId(bookmark.getUser().getId(), bookmark.getItem().getId())) {
      LOGGER.info("Bookmark already exists for user {} and item {}",
              bookmark.getUser().getId(), bookmark.getItem().getId());
      return bookmark.getId();
    }

    String sql = "INSERT INTO bookmarks (user_id, item_id) VALUES (?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();
    template.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
      ps.setLong(1, bookmark.getUser().getId());
      ps.setLong(2, bookmark.getItem().getId());
      return ps;
    }, keyHolder);
    return Objects.requireNonNull(keyHolder.getKey()).longValue();
  }

  /**
   * Remove bookmark boolean.
   *
   * @param bookmarkId the bookmark id
   * @return the boolean
   */
  public boolean removeBookmark(Long bookmarkId) {
    String sql = "DELETE FROM bookmarks WHERE id = ?";
    int rowsAffected = template.update(sql, bookmarkId);
    return rowsAffected > 0;
  }

  /**
   * Find bookmarks by user id list.
   *
   * @param userId the user id
   * @return the list
   */

public List<Item> findBookmarksByUserId(Long userId) {
    String sql = "SELECT i.* FROM items i " +
                 "JOIN bookmarks b ON i.id = b.item_id " +
                 "WHERE b.user_id = ?";
    return template.query(sql, new Object[]{userId}, (rs, rowNum) -> {
        Item item = new Item();
        item.setId(rs.getLong("id"));
        item.setName(rs.getString("name"));
        item.setBriefDescription(rs.getString("brief_description"));
        item.setFullDescription(rs.getString("full_description"));
        item.setPrice(rs.getDouble("price"));
        // Set other item properties as needed
        return item;
    });
}

  public boolean findByUserIdAndItemId(Long userId, Long itemId) {
    String sql = "SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?";
    Integer count = template.queryForObject(sql, Integer.class, userId, itemId);
    System.out.println("SQL: " + count);
    return count != null && count > 0;
}

  /**
   * Returns a list of bookmarks belonging to a user with the given email address.
   *
   * @param email the email address of the user whose bookmarks to retrieve
   * @return a list of bookmarks belonging to the user with the given email address
   */
  public List<Bookmark> findByUserEmail(String email) {
    String sql = "SELECT b.id, b.user_id, b.item_id " +
            "FROM bookmarks b " +
            "JOIN users u ON b.user_id = u.id " +
            "WHERE u.email = ?";
    return template.query(sql, new Object[]{email}, createBookmarkRowMapper());
  }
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
   * Creates a User object with only the ID set.
   *
   * @param userId the user ID
   * @return User object with ID set
   */
  private User createUserWithId(Long userId) {
    User user = new User();
    user.setId(userId);
    return user;
  }

  /**
   * Creates an Item object with only the ID set.
   *
   * @param itemId the item ID
   * @return Item object with ID set
   */
  private Item createItemWithId(Long itemId) {
    Item item = new Item();
    item.setId(itemId);
    return item;
  }
}

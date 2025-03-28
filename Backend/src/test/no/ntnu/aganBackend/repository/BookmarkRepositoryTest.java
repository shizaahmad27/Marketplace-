package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.*;

import no.ntnu.aganBackend.model.Bookmark;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class BookmarkRepositoryTest {

  @Autowired
  private BookmarkRepository bookmarkRepository;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  private User testUser;
  private Item testItem;
  private Bookmark testBookmark;

  @BeforeEach
  void setUp() {
    // Clear any existing data (in reverse order of dependencies)
    try {
      jdbcTemplate.update("DELETE FROM bookmarks");
      jdbcTemplate.update("DELETE FROM items");
      jdbcTemplate.update("DELETE FROM users");
      jdbcTemplate.update("DELETE FROM categories");
      jdbcTemplate.update("DELETE FROM location");
    } catch (Exception e) {
      // Ignore errors if tables don't exist or have additional constraints
    }

    // Insert a test user
    jdbcTemplate.update(
            "INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
            1L, "Ola", "Nordmann", "ola123", "hash123", "ola@nordmann.com", Role.USER.toString()
    );

    // Insert a test category (needed for item)
    jdbcTemplate.update(
            "INSERT INTO categories (id, name, description) VALUES (?, ?, ?)",
            1L, "Test Category", "Test Category Description"
    );

    // Insert a test location (needed for item)
    jdbcTemplate.update(
            "INSERT INTO location (id, longitude, latitude) VALUES (?, ?, ?)",
            1L, 10.123456, 60.123456
    );

    // Insert a test item (now with valid foreign keys)
    jdbcTemplate.update(
            "INSERT INTO items (id, name, brief_description, full_description, price, category_id, location_id, seller_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            1L, "Test Item", "Brief desc", "Detailed desc", 100.0, 1L, 1L, 1L
    );

    // Create model objects for tests
    testUser = new User();
    testUser.setId(1L);

    testItem = new Item();
    testItem.setId(1L);

    testBookmark = new Bookmark();
    testBookmark.setUser(testUser);
    testBookmark.setItem(testItem);
  }

  @Test
  void addBookmarkShouldReturnGeneratedId() {
    Long generatedId = bookmarkRepository.addBookmark(testBookmark);

    assertNotNull(generatedId, "Generated ID should not be null");
    assertTrue(generatedId > 0, "Generated ID should be positive");
  }

  @Test
  void removeBookmarkShouldReturnTrueForExistingBookmark() {
    Long bookmarkId = bookmarkRepository.addBookmark(testBookmark);

    boolean result = bookmarkRepository.removeBookmark(bookmarkId);

    assertTrue(result, "removeBookmark should return true for existing bookmark");
  }

  @Test
  void removeBookmarkShouldReturnFalseForNonExistentBookmark() {
    boolean result = bookmarkRepository.removeBookmark(999L);

    assertFalse(result, "removeBookmark should return false for non-existent bookmark");
  }

  @Test
  void findBookmarksByUserIdShouldReturnBookmarks() {
    bookmarkRepository.addBookmark(testBookmark);

    List<Bookmark> bookmarks = bookmarkRepository.findBookmarksByUserId(testUser.getId());

    assertNotNull(bookmarks, "Bookmarks list should not be null");
    assertFalse(bookmarks.isEmpty(), "Bookmarks list should not be empty");
    assertEquals(1, bookmarks.size(), "Should find exactly one bookmark");
    assertEquals(testUser.getId(), bookmarks.get(0).getUser().getId(), "Bookmark should be associated with test user");
    assertEquals(testItem.getId(), bookmarks.get(0).getItem().getId(), "Bookmark should be associated with test item");
  }

  @Test
  void findBookmarksByUserIdShouldReturnEmptyListForUserWithNoBookmarks() {
    User userWithNoBookmarks = new User();
    userWithNoBookmarks.setId(2L);

    List<Bookmark> bookmarks = bookmarkRepository.findBookmarksByUserId(userWithNoBookmarks.getId());

    assertNotNull(bookmarks, "Bookmarks list should not be null even when empty");
    assertTrue(bookmarks.isEmpty(), "Bookmarks list should be empty for user with no bookmarks");
  }

  @Test
  void findByUserEmailShouldReturnBookmarks() {
    bookmarkRepository.addBookmark(testBookmark);

    List<Bookmark> bookmarks = bookmarkRepository.findByUserEmail("ola@nordmann.com");

    assertNotNull(bookmarks, "Bookmarks list should not be null");
    assertFalse(bookmarks.isEmpty(), "Bookmarks list should not be empty");
    assertEquals(1, bookmarks.size(), "Should find exactly one bookmark");
    assertEquals(testUser.getId(), bookmarks.get(0).getUser().getId(), "Bookmark should be associated with test user");
    assertEquals(testItem.getId(), bookmarks.get(0).getItem().getId(), "Bookmark should be associated with test item");
  }

  @Test
  void findByUserEmailShouldReturnEmptyListForNonExistentEmail() {
    List<Bookmark> bookmarks = bookmarkRepository.findByUserEmail("nonexistent@example.com");

    assertNotNull(bookmarks, "Bookmarks list should not be null even when empty");
    assertTrue(bookmarks.isEmpty(), "Bookmarks list should be empty for non-existent email");
  }

  @Test
  void findByUserEmailShouldReturnEmptyListForUserWithNoBookmarks() {
    jdbcTemplate.update(
            "INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
            2L, "Per", "Persen", "per123", "hash456", "per@persen.com", Role.USER.toString()
    );

    List<Bookmark> bookmarks = bookmarkRepository.findByUserEmail("per@persen.com");

    assertNotNull(bookmarks, "Bookmarks list should not be null even when empty");
    assertTrue(bookmarks.isEmpty(), "Bookmarks list should be empty for user with no bookmarks");
  }
}
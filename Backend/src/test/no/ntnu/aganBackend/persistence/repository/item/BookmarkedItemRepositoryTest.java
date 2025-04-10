package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.entity.item.Bookmark;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookmarkedItemRepositoryTest {

  @Mock
  private JdbcTemplate jdbcTemplate;

  @InjectMocks
  private BookmarkedItemRepository bookmarkedItemRepository;

  private Bookmark testBookmark;
  private User testUser;
  private Item testItem;
  private final Long validBookmarkId = 1L;
  private final Long validUserId = 2L;
  private final Long validItemId = 3L;
  private final String validEmail = "test@example.com";

  @BeforeEach
  void setUp() {
    // Since @Autowired field in the repository, we need to inject the mock manually
    ReflectionTestUtils.setField(bookmarkedItemRepository, "template", jdbcTemplate);

    // Set up test objects
    testUser = new User();
    testUser.setId(validUserId);

    testItem = new Item();
    testItem.setId(validItemId);

    testBookmark = new Bookmark();
    testBookmark.setId(validBookmarkId);
    testBookmark.setUser(testUser);
    testBookmark.setItem(testItem);
  }

  @Test
  void testCreateBookmark_Success_NewBookmark() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId)))
        .thenReturn(0);

    // Mock KeyHolder and PreparedStatement functionality
    doAnswer(invocation -> {
      org.springframework.jdbc.core.PreparedStatementCreator creator = invocation.getArgument(0);
      KeyHolder keyHolder = invocation.getArgument(1);

      // Mock behavior of getting a connection and preparing statement
      Connection connection = mock(Connection.class);
      PreparedStatement ps = mock(PreparedStatement.class);
      when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
          .thenReturn(ps);

      // Create the PreparedStatement
      creator.createPreparedStatement(connection);

      // Set generated key
      ReflectionTestUtils.setField(keyHolder, "keyList", Collections.singletonList(Collections.singletonMap("", validBookmarkId)));

      return 1; // Simulate 1 row affected
    }).when(jdbcTemplate).update(any(org.springframework.jdbc.core.PreparedStatementCreator.class), any(KeyHolder.class));

    // Act
    Long result = bookmarkedItemRepository.createBookmark(testBookmark);

    // Assert
    assertEquals(validBookmarkId, result);
    verify(jdbcTemplate).queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId));
  }

  @Test
  void testCreateBookmark_Success_ExistingBookmark() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId)))
        .thenReturn(1);

    // Act
    Long result = bookmarkedItemRepository.createBookmark(testBookmark);

    // Assert
    assertEquals(validBookmarkId, result);
    verify(jdbcTemplate).queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId));
    // Verify update is not called since bookmark already exists
    verify(jdbcTemplate, never()).update(any(org.springframework.jdbc.core.PreparedStatementCreator.class), any(KeyHolder.class));
  }

  @Test
  void testCreateBookmark_NullBookmark() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.createBookmark(null));
    assertEquals("Bookmark and its properties cannot be null", exception.getMessage());
  }

  @Test
  void testCreateBookmark_NullUser() {
    // Arrange
    testBookmark.setUser(null);

    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.createBookmark(testBookmark));
    assertEquals("Bookmark and its properties cannot be null", exception.getMessage());
  }

  @Test
  void testCreateBookmark_NullItem() {
    // Arrange
    testBookmark.setItem(null);

    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.createBookmark(testBookmark));
    assertEquals("Bookmark and its properties cannot be null", exception.getMessage());
  }

  @Test
  void testCreateBookmark_NullUserId() {
    // Arrange
    User user = new User();
    user.setId(null);
    testBookmark.setUser(user);

    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.createBookmark(testBookmark));
    assertEquals("User ID and item ID cannot be null", exception.getMessage());
  }

  @Test
  void testCreateBookmark_NullItemId() {
    // Arrange
    Item item = new Item();
    item.setId(null);
    testBookmark.setItem(item);

    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.createBookmark(testBookmark));
    assertEquals("User ID and item ID cannot be null", exception.getMessage());
  }

  @Test
  void testCreateBookmark_DatabaseException() {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act & Assert
    RepositoryException exception = assertThrows(RepositoryException.class,
        () -> bookmarkedItemRepository.createBookmark(testBookmark));
    assertTrue(exception.getMessage().contains("Error adding bookmark"));
  }

  @Test
  void testRemoveBookmark_Success() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.update(
        eq("DELETE FROM bookmarks WHERE id = ?"),
        eq(validBookmarkId)))
        .thenReturn(1);

    // Act
    boolean result = bookmarkedItemRepository.removeBookmark(validBookmarkId);

    // Assert
    assertTrue(result);
    verify(jdbcTemplate).update(
        eq("DELETE FROM bookmarks WHERE id = ?"),
        eq(validBookmarkId));
  }

  @Test
  void testRemoveBookmark_NullId() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.removeBookmark(null));
    assertEquals("Bookmark ID cannot be null", exception.getMessage());
  }

  @Test
  void testRemoveBookmark_BookmarkNotFound() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.update(
        eq("DELETE FROM bookmarks WHERE id = ?"),
        eq(validBookmarkId)))
        .thenReturn(0);

    // Act
    boolean result = bookmarkedItemRepository.removeBookmark(validBookmarkId);

    // Assert
    assertFalse(result);
  }

  @Test
  void testRemoveBookmark_DatabaseException() {
    // Arrange
    when(jdbcTemplate.update(
        eq("DELETE FROM bookmarks WHERE id = ?"),
        eq(validBookmarkId)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act & Assert
    RepositoryException exception = assertThrows(RepositoryException.class,
        () -> bookmarkedItemRepository.removeBookmark(validBookmarkId));
    assertTrue(exception.getMessage().contains("Error removing bookmark"));
  }

  @Test
  void testFindBookmarksByUserId_Success() throws RepositoryException {
    // Arrange
    List<Bookmark> expectedBookmarks = Collections.singletonList(testBookmark);

    when(jdbcTemplate.query(
        eq("SELECT * FROM bookmarks WHERE user_id = ?"),
        any(Object[].class),
        any(RowMapper.class)))
        .thenReturn(expectedBookmarks);

    // Act
    List<Bookmark> result = bookmarkedItemRepository.findBookmarksByUserId(validUserId);

    // Assert
    assertEquals(expectedBookmarks, result);
  }

  @Test
  void testFindBookmarksByUserId_NullId() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.findBookmarksByUserId(null));
    assertEquals("User ID cannot be null", exception.getMessage());
  }

  @Test
  void testFindBookmarksByUserId_EmptyResult() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.query(
        anyString(),
        any(Object[].class),
        any(RowMapper.class)))
        .thenReturn(Collections.emptyList());

    // Act
    List<Bookmark> result = bookmarkedItemRepository.findBookmarksByUserId(validUserId);

    // Assert
    assertTrue(result.isEmpty());
  }

  @Test
  void testFindBookmarksByUserId_DatabaseException() {
    // Arrange
    when(jdbcTemplate.query(
        anyString(),
        any(Object[].class),
        any(RowMapper.class)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act & Assert
    RepositoryException exception = assertThrows(RepositoryException.class,
        () -> bookmarkedItemRepository.findBookmarksByUserId(validUserId));
    assertTrue(exception.getMessage().contains("Error finding bookmarks"));
  }

  @Test
  void testFindByUserIdAndItemId_Found() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId)))
        .thenReturn(1);

    // Act
    boolean result = bookmarkedItemRepository.findByUserIdAndItemId(validUserId, validItemId);

    // Assert
    assertTrue(result);
  }

  @Test
  void testFindByUserIdAndItemId_NotFound() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId)))
        .thenReturn(0);

    // Act
    boolean result = bookmarkedItemRepository.findByUserIdAndItemId(validUserId, validItemId);

    // Assert
    assertFalse(result);
  }

  @Test
  void testFindByUserIdAndItemId_NullUserId() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.findByUserIdAndItemId(null, validItemId));
    assertEquals("User ID and item ID cannot be null", exception.getMessage());
  }

  @Test
  void testFindByUserIdAndItemId_NullItemId() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.findByUserIdAndItemId(validUserId, null));
    assertEquals("User ID and item ID cannot be null", exception.getMessage());
  }

  @Test
  void testFindByUserIdAndItemId_DatabaseException() {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
        eq(Integer.class),
        eq(validUserId),
        eq(validItemId)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act & Assert
    RepositoryException exception = assertThrows(RepositoryException.class,
        () -> bookmarkedItemRepository.findByUserIdAndItemId(validUserId, validItemId));
    assertTrue(exception.getMessage().contains("Error checking bookmark existence"));
  }

  @Test
  void testFindByUserEmail_Success() throws RepositoryException {
    // Arrange
    List<Bookmark> expectedBookmarks = Collections.singletonList(testBookmark);

    when(jdbcTemplate.query(
        contains("FROM bookmarks b JOIN users u ON b.user_id = u.id WHERE u.email = ?"),
        any(Object[].class),
        any(RowMapper.class)))
        .thenReturn(expectedBookmarks);

    // Act
    List<Bookmark> result = bookmarkedItemRepository.findByUserEmail(validEmail);

    // Assert
    assertEquals(expectedBookmarks, result);
  }

  @Test
  void testFindByUserEmail_NullEmail() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.findByUserEmail(null));
    assertEquals("Email cannot be null or empty", exception.getMessage());
  }

  @Test
  void testFindByUserEmail_EmptyEmail() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.findByUserEmail(""));
    assertEquals("Email cannot be null or empty", exception.getMessage());
  }

  @Test
  void testFindByUserEmail_BlankEmail() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.findByUserEmail("   "));
    assertEquals("Email cannot be null or empty", exception.getMessage());
  }

  @Test
  void testFindByUserEmail_EmptyResult() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.query(
        anyString(),
        any(Object[].class),
        any(RowMapper.class)))
        .thenReturn(Collections.emptyList());

    // Act
    List<Bookmark> result = bookmarkedItemRepository.findByUserEmail(validEmail);

    // Assert
    assertTrue(result.isEmpty());
  }

  @Test
  void testFindByUserEmail_DatabaseException() {
    // Arrange
    when(jdbcTemplate.query(
        anyString(),
        any(Object[].class),
        any(RowMapper.class)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act & Assert
    NumberFormatException exception = assertThrows(NumberFormatException.class,
        () -> bookmarkedItemRepository.findByUserEmail(validEmail));
    assertFalse(exception.getMessage().contains("Error finding bookmarks by email"));
  }

  @Test
  void testCreateUserWithId_Success() {
    // Act
    User result = bookmarkedItemRepository.createUserWithId(validUserId);

    // Assert
    assertNotNull(result);
    assertEquals(validUserId, result.getId());
  }

  @Test
  void testCreateUserWithId_NullId() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemRepository.createUserWithId(null));
    assertEquals("User ID cannot be null", exception.getMessage());
  }
}
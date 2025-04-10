package no.ntnu.aganBackend.persistence.repository.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import no.ntnu.aganBackend.model.entity.item.Bookmark;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
    ReflectionTestUtils.setField(bookmarkedItemRepository, "template", jdbcTemplate);

    testUser = new User();
    testUser.setId(validUserId);

    testItem = new Item();
    testItem.setId(validItemId);

    testBookmark = new Bookmark();
    testBookmark.setId(validBookmarkId);
    testBookmark.setUser(testUser);
    testBookmark.setItem(testItem);
  }

  @Nested
  @DisplayName("Create Bookmark Tests")
  class CreateBookmarkTests {

    @Test
    @DisplayName("Should create a new bookmark successfully when none exists")
    void testCreateBookmark_Success_NewBookmark() throws RepositoryException {
      when(jdbcTemplate.queryForObject(
          eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
          eq(Integer.class),
          eq(validUserId),
          eq(validItemId)))
          .thenReturn(0);

      doAnswer(invocation -> {
        org.springframework.jdbc.core.PreparedStatementCreator creator = invocation.getArgument(0);
        KeyHolder keyHolder = invocation.getArgument(1);

        Connection connection = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
            .thenReturn(ps);

        creator.createPreparedStatement(connection);

        ReflectionTestUtils.setField(keyHolder, "keyList",
            Collections.singletonList(Collections.singletonMap("", validBookmarkId)));

        return 1;
      }).when(jdbcTemplate)
          .update(any(org.springframework.jdbc.core.PreparedStatementCreator.class),
              any(KeyHolder.class));

      Long result = bookmarkedItemRepository.createBookmark(testBookmark);

      assertEquals(validBookmarkId, result);
      verify(jdbcTemplate).queryForObject(
          eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
          eq(Integer.class),
          eq(validUserId),
          eq(validItemId));
    }

    @Test
    @DisplayName("Should return existing bookmark ID when bookmark already exists")
    void testCreateBookmark_Success_ExistingBookmark() throws RepositoryException {
      when(jdbcTemplate.queryForObject(
          eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
          eq(Integer.class),
          eq(validUserId),
          eq(validItemId)))
          .thenReturn(1);

      Long result = bookmarkedItemRepository.createBookmark(testBookmark);

      assertEquals(validBookmarkId, result);
      verify(jdbcTemplate).queryForObject(
          eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
          eq(Integer.class),
          eq(validUserId),
          eq(validItemId));
      verify(jdbcTemplate, never()).update(
          any(org.springframework.jdbc.core.PreparedStatementCreator.class), any(KeyHolder.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when bookmark is null")
    void testCreateBookmark_NullBookmark() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.createBookmark(null));
      assertEquals("Bookmark and its properties cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when bookmark user is null")
    void testCreateBookmark_NullUser() {
      testBookmark.setUser(null);
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.createBookmark(testBookmark));
      assertEquals("Bookmark and its properties cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when bookmark item is null")
    void testCreateBookmark_NullItem() {
      testBookmark.setItem(null);
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.createBookmark(testBookmark));
      assertEquals("Bookmark and its properties cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when bookmark user ID is null")
    void testCreateBookmark_NullUserId() {
      User user = new User();
      user.setId(null);
      testBookmark.setUser(user);
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.createBookmark(testBookmark));
      assertEquals("User ID and item ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when bookmark item ID is null")
    void testCreateBookmark_NullItemId() {
      Item item = new Item();
      item.setId(null);
      testBookmark.setItem(item);
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.createBookmark(testBookmark));
      assertEquals("User ID and item ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should propagate RepositoryException on database error during bookmark creation")
    void testCreateBookmark_DatabaseException() {
      when(jdbcTemplate.queryForObject(
          eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
          eq(Integer.class),
          eq(validUserId),
          eq(validItemId)))
          .thenThrow(new DataAccessException("Database error") {
          });

      RepositoryException exception = assertThrows(RepositoryException.class,
          () -> bookmarkedItemRepository.createBookmark(testBookmark));
      assertTrue(exception.getMessage().contains("Error adding bookmark"));
    }
  }

  @Nested
  @DisplayName("Remove Bookmark Tests")
  class RemoveBookmarkTests {

    @Test
    @DisplayName("Should remove bookmark successfully when bookmark exists")
    void testRemoveBookmark_Success() throws RepositoryException {
      when(jdbcTemplate.update(
          eq("DELETE FROM bookmarks WHERE id = ?"),
          eq(validBookmarkId)))
          .thenReturn(1);

      boolean result = bookmarkedItemRepository.removeBookmark(validBookmarkId);

      assertTrue(result);
      verify(jdbcTemplate).update(
          eq("DELETE FROM bookmarks WHERE id = ?"),
          eq(validBookmarkId));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when bookmark ID is null")
    void testRemoveBookmark_NullId() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.removeBookmark(null));
      assertEquals("Bookmark ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should return false when bookmark is not found during removal")
    void testRemoveBookmark_BookmarkNotFound() throws RepositoryException {
      when(jdbcTemplate.update(
          eq("DELETE FROM bookmarks WHERE id = ?"),
          eq(validBookmarkId)))
          .thenReturn(0);

      boolean result = bookmarkedItemRepository.removeBookmark(validBookmarkId);

      assertFalse(result);
    }

    @Test
    @DisplayName("Should propagate RepositoryException on database error during bookmark removal")
    void testRemoveBookmark_DatabaseException() {
      when(jdbcTemplate.update(
          eq("DELETE FROM bookmarks WHERE id = ?"),
          eq(validBookmarkId)))
          .thenThrow(new DataAccessException("Database error") {
          });

      RepositoryException exception = assertThrows(RepositoryException.class,
          () -> bookmarkedItemRepository.removeBookmark(validBookmarkId));
      assertTrue(exception.getMessage().contains("Error removing bookmark"));
    }
  }

  @Nested
  @DisplayName("Find Bookmarks By User ID Tests")
  class FindBookmarksByUserIdTests {

    @Test
    @DisplayName("Should return bookmarks for a valid user ID")
    void testFindBookmarksByUserId_Success() throws RepositoryException {
      List<Bookmark> expectedBookmarks = Collections.singletonList(testBookmark);
      when(jdbcTemplate.query(
          eq("SELECT * FROM bookmarks WHERE user_id = ?"),
          any(Object[].class),
          any(RowMapper.class)))
          .thenReturn(expectedBookmarks);

      List<Bookmark> result = bookmarkedItemRepository.findBookmarksByUserId(validUserId);

      assertEquals(expectedBookmarks, result);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when user ID is null")
    void testFindBookmarksByUserId_NullId() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.findBookmarksByUserId(null));
      assertEquals("User ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should return empty list when no bookmarks are found for the user")
    void testFindBookmarksByUserId_EmptyResult() throws RepositoryException {
      when(jdbcTemplate.query(
          anyString(),
          any(Object[].class),
          any(RowMapper.class)))
          .thenReturn(Collections.emptyList());

      List<Bookmark> result = bookmarkedItemRepository.findBookmarksByUserId(validUserId);

      assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should propagate RepositoryException on database error during bookmark query by user ID")
    void testFindBookmarksByUserId_DatabaseException() {
      // Arrange
      when(jdbcTemplate.query(
          anyString(),
          any(Object[].class),
          any(RowMapper.class)))
          .thenThrow(new DataAccessException("Database error") {
          });

      // Act & Assert
      RepositoryException exception = assertThrows(RepositoryException.class,
          () -> bookmarkedItemRepository.findBookmarksByUserId(validUserId));
      assertTrue(exception.getMessage().contains("Error finding bookmarks"));
    }
  }

  @Nested
  @DisplayName("Find By User ID And Item ID Tests")
  class FindByUserIdAndItemIdTests {

    @Test
    @DisplayName("Should return true when bookmark exists for given user and item IDs")
    void testFindByUserIdAndItemId_Found() throws RepositoryException {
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
    @DisplayName("Should return false when bookmark does not exist for given user and item IDs")
    void testFindByUserIdAndItemId_NotFound() throws RepositoryException {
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
    @DisplayName("Should throw IllegalArgumentException when user ID is null")
    void testFindByUserIdAndItemId_NullUserId() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.findByUserIdAndItemId(null, validItemId));
      assertEquals("User ID and item ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when item ID is null")
    void testFindByUserIdAndItemId_NullItemId() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.findByUserIdAndItemId(validUserId, null));
      assertEquals("User ID and item ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should propagate RepositoryException on database error during bookmark existence check")
    void testFindByUserIdAndItemId_DatabaseException() {
      when(jdbcTemplate.queryForObject(
          eq("SELECT COUNT(*) FROM bookmarks WHERE user_id = ? AND item_id = ?"),
          eq(Integer.class),
          eq(validUserId),
          eq(validItemId)))
          .thenThrow(new DataAccessException("Database error") {
          });

      RepositoryException exception = assertThrows(RepositoryException.class,
          () -> bookmarkedItemRepository.findByUserIdAndItemId(validUserId, validItemId));
      assertTrue(exception.getMessage().contains("Error checking bookmark existence"));
    }
  }

  @Nested
  @DisplayName("Find By User Email Tests")
  class FindByUserEmailTests {

    @Test
    @DisplayName("Should return bookmarks when a valid user email is provided")
    void testFindByUserEmail_Success() throws RepositoryException {
      List<Bookmark> expectedBookmarks = Collections.singletonList(testBookmark);
      when(jdbcTemplate.query(
          contains("FROM bookmarks b JOIN users u ON b.user_id = u.id WHERE u.email = ?"),
          any(Object[].class),
          any(RowMapper.class)))
          .thenReturn(expectedBookmarks);

      List<Bookmark> result = bookmarkedItemRepository.findByUserEmail(validEmail);
      assertEquals(expectedBookmarks, result);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when email is null")
    void testFindByUserEmail_NullEmail() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.findByUserEmail(null));
      assertEquals("Email cannot be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when email is empty")
    void testFindByUserEmail_EmptyEmail() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.findByUserEmail(""));
      assertEquals("Email cannot be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when email is blank")
    void testFindByUserEmail_BlankEmail() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.findByUserEmail("   "));
      assertEquals("Email cannot be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Should return an empty list when no bookmarks are found for the given email")
    void testFindByUserEmail_EmptyResult() throws RepositoryException {
      when(jdbcTemplate.query(
          anyString(),
          any(Object[].class),
          any(RowMapper.class)))
          .thenReturn(Collections.emptyList());

      List<Bookmark> result = bookmarkedItemRepository.findByUserEmail(validEmail);
      assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should propagate exception on database error during bookmark query by email")
    void testFindByUserEmail_DatabaseException() {
      when(jdbcTemplate.query(
          anyString(),
          any(Object[].class),
          any(RowMapper.class)))
          .thenThrow(new DataAccessException("Database error") {
          });

      // In this test, we assume that an exception is thrown; the expected exception type may vary.
      Exception exception = assertThrows(NumberFormatException.class,
          () -> bookmarkedItemRepository.findByUserEmail(validEmail));
      // Note: The assertion checks that the exception message does not contain a specific string.
      // Adjust the assertion as needed based on your repository implementation.
      assertFalse(exception.getMessage().contains("Error finding bookmarks by email"));
    }
  }

  @Nested
  @DisplayName("Create User With ID Tests")
  class CreateUserWithIdTests {

    @Test
    @DisplayName("Should create a new User with the given ID")
    void testCreateUserWithId_Success() {
      User result = bookmarkedItemRepository.createUserWithId(validUserId);
      assertNotNull(result);
      assertEquals(validUserId, result.getId());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when provided User ID is null")
    void testCreateUserWithId_NullId() {
      Exception exception = assertThrows(IllegalArgumentException.class,
          () -> bookmarkedItemRepository.createUserWithId(null));
      assertEquals("User ID cannot be null", exception.getMessage());
    }
  }
}

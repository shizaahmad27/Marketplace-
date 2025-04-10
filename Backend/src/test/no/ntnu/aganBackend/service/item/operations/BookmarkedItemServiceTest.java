package no.ntnu.aganBackend.service.item.operations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.item.Bookmark;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.item.BookmarkedItemRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookmarkedItemServiceTest {

  @Mock
  private BookmarkedItemRepository bookmarkedItemRepository;

  @Mock
  private ItemRepository itemRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private NotificationRepository notificationRepository;

  @Mock
  private ObjectMapper objectMapper;

  @InjectMocks
  private BookmarkedItemService bookmarkedItemService;

  private Item testItem;
  private User testUser;
  private User testSeller;
  private Bookmark testBookmark;

  private final Long validUserId = 1L;
  private final Long validItemId = 2L;
  private final Long validSellerId = 3L;
  private final Long validBookmarkId = 4L;
  private final String validEmail = "test@example.com";

  @BeforeEach
  void setUp() {
    // Set up test objects
    testUser = new User();
    testUser.setId(validUserId);
    testUser.setUsername("testuser");

    testSeller = new User();
    testSeller.setId(validSellerId);
    testSeller.setUsername("seller");

    testItem = new Item();
    testItem.setId(validItemId);
    testItem.setName("Test Item");
    testItem.setSeller(testSeller);

    testBookmark = new Bookmark();
    testBookmark.setId(validBookmarkId);
    testBookmark.setUser(testUser);
    testBookmark.setItem(testItem);
  }

  @Test
  void testCreateBookmark_Success() throws Exception {
    // Arrange
    when(bookmarkedItemRepository.createUserWithId(validUserId)).thenReturn(testUser);
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(objectMapper.writeValueAsString(any())).thenReturn("{\"name\":\"Test Item\",\"itemId\":2}");
    when(bookmarkedItemRepository.createBookmark(any(Bookmark.class))).thenReturn(validBookmarkId);

    // Act
    Long result = bookmarkedItemService.createBookmark(validUserId, validItemId);

    // Assert
    assertEquals(validBookmarkId, result);

    // Verify repository calls
    verify(bookmarkedItemRepository).createUserWithId(validUserId);
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validSellerId);

    // Verify notification creation
    ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
    verify(notificationRepository).save(notificationCaptor.capture());

    Notification savedNotification = notificationCaptor.getValue();
    assertEquals("bookmark", savedNotification.getType());
    assertEquals(testSeller, savedNotification.getUser());
    assertEquals(true, savedNotification.isClickable());
    assertEquals(true, savedNotification.isUnread());

    // Verify bookmark creation
    ArgumentCaptor<Bookmark> bookmarkCaptor = ArgumentCaptor.forClass(Bookmark.class);
    verify(bookmarkedItemRepository).createBookmark(bookmarkCaptor.capture());

    Bookmark createdBookmark = bookmarkCaptor.getValue();
    assertEquals(testUser, createdBookmark.getUser());
    assertEquals(testItem, createdBookmark.getItem());
  }

  @Test
  void testCreateBookmark_NullUserId() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemService.createBookmark(null, validItemId));
    assertEquals("User ID cannot be null", exception.getMessage());

    // Verify no repository calls were made
    verifyNoInteractions(bookmarkedItemRepository, itemRepository, userRepository, notificationRepository);
  }

  @Test
  void testCreateBookmark_NullItemId() {
    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> bookmarkedItemService.createBookmark(validUserId, null));
    assertEquals("Item ID cannot be null", exception.getMessage());

    // Verify no repository calls were made
    verifyNoInteractions(bookmarkedItemRepository, itemRepository, userRepository, notificationRepository);
  }

  @Test
  void testCreateBookmark_ItemNotFound() throws NotFoundException {
    // Arrange
    when(bookmarkedItemRepository.createUserWithId(validUserId)).thenReturn(testUser);
    when(itemRepository.getItemById(validItemId)).thenThrow(new NotFoundException("Item not found"));

    // Act & Assert
    assertThrows(NotFoundException.class,
        () -> bookmarkedItemService.createBookmark(validUserId, validItemId));

    // Verify repository calls
    verify(bookmarkedItemRepository).createUserWithId(validUserId);
    verify(itemRepository).getItemById(validItemId);
    verifyNoInteractions(notificationRepository);
  }

  @Test
  void testCreateBookmark_SellerNotFound() throws NotFoundException {
    // Arrange
    when(bookmarkedItemRepository.createUserWithId(validUserId)).thenReturn(testUser);
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validSellerId)).thenThrow(new NotFoundException("Seller not found"));

    // Act & Assert
    assertThrows(NotFoundException.class,
        () -> bookmarkedItemService.createBookmark(validUserId, validItemId));

    // Verify repository calls
    verify(bookmarkedItemRepository).createUserWithId(validUserId);
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validSellerId);
    verifyNoInteractions(notificationRepository);
  }

  @Test
  void testCreateBookmark_JsonProcessingException() throws Exception {
    // Arrange
    when(bookmarkedItemRepository.createUserWithId(validUserId)).thenReturn(testUser);
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("JSON error") {});

    // Act & Assert
    Exception exception = assertThrows(RuntimeException.class,
        () -> bookmarkedItemService.createBookmark(validUserId, validItemId));
    assertTrue(exception.getMessage().contains("System error creating bookmark"));

    // Verify repository calls
    verify(bookmarkedItemRepository).createUserWithId(validUserId);
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validSellerId);
    verifyNoMoreInteractions(bookmarkedItemRepository);
  }

  @Test
  void testCreateBookmark_RepositoryException() throws Exception {
    // Arrange
    when(bookmarkedItemRepository.createUserWithId(validUserId)).thenReturn(testUser);
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(objectMapper.writeValueAsString(any())).thenReturn("{\"name\":\"Test Item\",\"itemId\":2}");
    when(bookmarkedItemRepository.createBookmark(any(Bookmark.class)))
        .thenThrow(new RepositoryException("Database error"));

    // Act & Assert
    Exception exception = assertThrows(RuntimeException.class,
        () -> bookmarkedItemService.createBookmark(validUserId, validItemId));
    assertTrue(exception.getMessage().contains("System error creating bookmark"));
  }

  @Test
  void testDeleteBookmark_Success() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.removeBookmark(validBookmarkId)).thenReturn(true);

    // Act
    boolean result = bookmarkedItemService.deleteBookmark(validBookmarkId);

    // Assert
    assertTrue(result);
    verify(bookmarkedItemRepository).removeBookmark(validBookmarkId);
  }

  @Test
  void testDeleteBookmark_NullId() {
    // Act
    boolean result = bookmarkedItemService.deleteBookmark(null);

    // Assert
    assertFalse(result);
    verifyNoInteractions(bookmarkedItemRepository);
  }

  @Test
  void testDeleteBookmark_NotFound() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.removeBookmark(validBookmarkId)).thenReturn(false);

    // Act
    boolean result = bookmarkedItemService.deleteBookmark(validBookmarkId);

    // Assert
    assertFalse(result);
    verify(bookmarkedItemRepository).removeBookmark(validBookmarkId);
  }

  @Test
  void testDeleteBookmark_RepositoryException() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.removeBookmark(validBookmarkId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = bookmarkedItemService.deleteBookmark(validBookmarkId);

    // Assert
    assertFalse(result);
    verify(bookmarkedItemRepository).removeBookmark(validBookmarkId);
  }

  @Test
  void testGetBookmarksByUserId_Success() throws RepositoryException {
    // Arrange
    List<Bookmark> expectedBookmarks = Collections.singletonList(testBookmark);
    when(bookmarkedItemRepository.findBookmarksByUserId(validUserId)).thenReturn(expectedBookmarks);

    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserId(validUserId);

    // Assert
    assertEquals(expectedBookmarks, result);
    verify(bookmarkedItemRepository).findBookmarksByUserId(validUserId);
  }

  @Test
  void testGetBookmarksByUserId_NullId() {
    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserId(null);

    // Assert
    assertNull(result);
    verifyNoInteractions(bookmarkedItemRepository);
  }

  @Test
  void testGetBookmarksByUserId_RepositoryException() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.findBookmarksByUserId(validUserId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserId(validUserId);

    // Assert
    assertTrue(result.isEmpty());
    verify(bookmarkedItemRepository).findBookmarksByUserId(validUserId);
  }

  @Test
  void testGetBookmarksByUserEmail_Success() throws RepositoryException {
    // Arrange
    List<Bookmark> expectedBookmarks = Collections.singletonList(testBookmark);
    when(bookmarkedItemRepository.findByUserEmail(validEmail)).thenReturn(expectedBookmarks);

    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserEmail(validEmail);

    // Assert
    assertEquals(expectedBookmarks, result);
    verify(bookmarkedItemRepository).findByUserEmail(validEmail);
  }

  @Test
  void testGetBookmarksByUserEmail_NullEmail() {
    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserEmail(null);

    // Assert
    assertNull(result);
    verifyNoInteractions(bookmarkedItemRepository);
  }

  @Test
  void testGetBookmarksByUserEmail_EmptyEmail() {
    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserEmail("");

    // Assert
    assertNull(result);
    verifyNoInteractions(bookmarkedItemRepository);
  }

  @Test
  void testGetBookmarksByUserEmail_BlankEmail() {
    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserEmail("   ");

    // Assert
    assertNull(result);
    verifyNoInteractions(bookmarkedItemRepository);
  }

  @Test
  void testGetBookmarksByUserEmail_RepositoryException() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.findByUserEmail(validEmail))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    List<Bookmark> result = bookmarkedItemService.getBookmarksByUserEmail(validEmail);

    // Assert
    assertTrue(result.isEmpty());
    verify(bookmarkedItemRepository).findByUserEmail(validEmail);
  }

  @Test
  void testHasUserBookmarkedItem_True() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.findByUserIdAndItemId(validUserId, validItemId)).thenReturn(true);

    // Act
    boolean result = bookmarkedItemService.hasUserBookmarkedItem(validUserId, validItemId);

    // Assert
    assertTrue(result);
    verify(bookmarkedItemRepository).findByUserIdAndItemId(validUserId, validItemId);
  }

  @Test
  void testHasUserBookmarkedItem_False() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.findByUserIdAndItemId(validUserId, validItemId)).thenReturn(false);

    // Act
    boolean result = bookmarkedItemService.hasUserBookmarkedItem(validUserId, validItemId);

    // Assert
    assertFalse(result);
    verify(bookmarkedItemRepository).findByUserIdAndItemId(validUserId, validItemId);
  }

  @Test
  void testHasUserBookmarkedItem_NullParameters() {
    // Act
    boolean result = bookmarkedItemService.hasUserBookmarkedItem(null, validItemId);

    // Assert
    assertFalse(result);
    verifyNoInteractions(bookmarkedItemRepository);
  }

  @Test
  void testHasUserBookmarkedItem_RepositoryException() throws RepositoryException {
    // Arrange
    when(bookmarkedItemRepository.findByUserIdAndItemId(validUserId, validItemId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = bookmarkedItemService.hasUserBookmarkedItem(validUserId, validItemId);

    // Assert
    assertFalse(result);
    verify(bookmarkedItemRepository).findByUserIdAndItemId(validUserId, validItemId);
  }
}
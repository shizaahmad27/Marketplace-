package no.ntnu.aganBackend.service.item.operations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <h3>BookmarkedItemService</h3>
 *
 * <p>This service provides functionality to create, delete, and retrieve bookmarks.
 * It handles user interactions with bookmarked items and manages the notification
 * process when items are bookmarked.</p>
 * <p>
 * Responsibility: Handles business logic for bookmark operations
 *
 * @see no.ntnu.aganBackend.model.entity.item.Bookmark
 * @see no.ntnu.aganBackend.model.entity.item.Item
 * @see no.ntnu.aganBackend.persistence.repository.item.BookmarkedItemRepository
 * @see no.ntnu.aganBackend.model.entity.user.User
 */
@Service
public class BookmarkedItemService {

  /**
   * Logger for tracking service operations and errors related to bookmark management.
   */
  private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkedItemService.class);

  /**
   * Repository for accessing and managing bookmark data in the database.
   */
  @Autowired
  private BookmarkedItemRepository bookmarkedItemRepository;

  /**
   * Repository for accessing and managing item data in the database.
   */
  @Autowired
  private ItemRepository itemRepository;

  /**
   * Repository for accessing and managing user data in the database.
   */
  @Autowired
  private UserRepository userRepository;

  /**
   * Repository for creating and managing notifications when items are bookmarked.
   */
  @Autowired
  private NotificationRepository notificationRepository;

  /**
   * JSON mapper for serializing and deserializing notification data.
   */
  @Autowired
  private ObjectMapper objectMapper;

  /**
   * Creates a new bookmark for a user and item.
   * <p>
   * Validates user and item existence, creates the bookmark,
   * and sends a notification to the item seller.
   *
   * @param userId the ID of the user
   * @param itemId the ID of the item
   * @return the created bookmark's ID
   * @throws NotFoundException        if user or item doesn't exist
   * @throws IllegalArgumentException if userId or itemId is invalid
   * @throws RuntimeException         if a system error occurs
   */
  public Long createBookmark(Long userId, Long itemId) throws NotFoundException {
    LOGGER.info("Creating bookmark for user ID {} and item ID {}", userId, itemId);

    validateBookmarkParameters(userId, itemId);

    try {
      User user = bookmarkedItemRepository.createUserWithId(userId);
      Item item = getItemForBookmark(itemId);
      Bookmark bookmark = createBookmarkObject(user, item);

      createAndSaveNotification(item);

      return bookmarkedItemRepository.createBookmark(bookmark);
    } catch (IllegalArgumentException e) {
      LOGGER.error("Invalid parameters for bookmark creation: {}", e.getMessage());
      throw e;
    } catch (NotFoundException e) {
      LOGGER.warn("Cannot create bookmark: {}", e.getMessage());
      throw e;
    } catch (Exception e) {
      LOGGER.error("Unexpected error creating bookmark: {}", e.getMessage());
      throw new RuntimeException("System error creating bookmark: " + e.getMessage(), e);
    }
  }

  /**
   * Validates bookmark creation parameters.
   *
   * @param userId the user ID
   * @param itemId the item ID
   * @throws IllegalArgumentException if parameters are invalid
   */
  private void validateBookmarkParameters(Long userId, Long itemId) {
    if (userId == null) {
      throw new IllegalArgumentException("User ID cannot be null");
    }
    if (itemId == null) {
      throw new IllegalArgumentException("Item ID cannot be null");
    }
  }

  /**
   * Gets all bookmarked items for a user by user ID.
   *
   * @param userId the ID of the user
   * @return list of items bookmarked by the user
   */
  public List<Item> getBookmarkedItemsByUserId(Long userId) {
    if (userId == null) {
      LOGGER.error("Cannot get bookmarks: userId is null");
      return null;
    }
    try {
      LOGGER.info("Fetching bookmarks for user with ID {}", userId);
      return bookmarkedItemRepository.findBookmarkedItemsByUserId(userId);
    } catch (RepositoryException e) {
      LOGGER.error("Error fetching bookmarks for user ID {}: {}", userId, e.getMessage());
      return List.of();
    }
  }

  /**
   * Gets the item for bookmark creation.
   *
   * @param itemId the item ID
   * @return the item object
   * @throws NotFoundException if item doesn't exist
   */
  private Item getItemForBookmark(Long itemId) throws NotFoundException {
    Item item = itemRepository.getItemById(itemId);
    if (item == null) {
      LOGGER.error("Item with ID {} not found", itemId);
    }
    return item;
  }

  /**
   * Creates a bookmark object from user and item.
   *
   * @param user the user
   * @param item the item
   * @return the bookmark object
   */
  private Bookmark createBookmarkObject(User user, Item item) {
    Bookmark bookmark = new Bookmark();
    bookmark.setUser(user);
    bookmark.setItem(item);
    return bookmark;
  }

  /**
   * Creates and saves a notification for the item seller.
   *
   * @param item the bookmarked item
   * @throws JsonProcessingException if JSON serialization fails
   * @throws NotFoundException       if seller doesn't exist
   */
  private void createAndSaveNotification(Item item)
      throws JsonProcessingException, NotFoundException {
    User seller = userRepository.findUserById(item.getSeller().getId());

    Notification notification = new Notification();
    notification.setType("bookmark");
    notification.setTime(LocalDateTime.now());
    notification.setClickable(true);
    notification.setUnread(true);
    notification.setUser(seller);

    Map<String, Object> notificationData = new HashMap<>();
    notificationData.put("name", item.getName());
    notificationData.put("itemId", item.getId());
    notification.setData(objectMapper.writeValueAsString(notificationData));

    notificationRepository.save(notification);
    LOGGER.info("Created bookmark notification for seller ID {}", seller.getId());
  }

  /**
   * Deletes a bookmark by its ID.
   *
   * @param bookmarkId the ID of the bookmark to delete
   * @return true if deletion was successful, false if bookmark doesn't exist
   * @throws IllegalArgumentException if bookmarkId is null
   * @throws RuntimeException         if a database error occurs
   */
  public boolean deleteBookmark(Long bookmarkId) {
    if (bookmarkId == null) {
      LOGGER.error("Cannot delete bookmark: bookmarkId is null");
      return false;
    }

    try {
      LOGGER.info("Deleting bookmark with ID {}", bookmarkId);
      boolean deleted = bookmarkedItemRepository.removeBookmark(bookmarkId);

      if (deleted) {
        LOGGER.info("Successfully deleted bookmark with ID {}", bookmarkId);
      } else {
        LOGGER.warn("No bookmark found with ID {}", bookmarkId);
      }

      return deleted;
    } catch (RepositoryException e) {
      LOGGER.error("Error deleting bookmark with ID {}: {}", bookmarkId, e.getMessage());
      return false;
    }
  }

  /**
   * Gets all bookmarks for a user by user ID
   *
   * @param userId the ID of the user
   * @return list of bookmarks belonging to the user
   * @throws IllegalArgumentException if userId is null
   */
  public List<Bookmark> getBookmarksByUserId(Long userId) {
    if (userId == null) {
      LOGGER.error("Cannot get bookmarks: userId is null");
      return null;
    }

    try {
      LOGGER.info("Fetching bookmarks for user with ID {}", userId);
      return bookmarkedItemRepository.findBookmarksByUserId(userId);
    } catch (RepositoryException e) {
      LOGGER.error("Error fetching bookmarks for user ID {}: {}", userId, e.getMessage());
      return List.of();
    }
  }

  /**
   * /**
   * Gets all bookmarks for a user by their email address
   *
   * @param email the email address of the user
   * @return list of bookmarks belonging to the user
   * @throws IllegalArgumentException if email is null or empty
   */
  public List<Bookmark> getBookmarksByUserEmail(String email) {
    if (email == null || email.trim().isEmpty()) {
      LOGGER.error("Cannot get bookmarks: email is null or empty");
      return null;
    }

    try {
      LOGGER.info("Fetching bookmarks for user with email {}", email);
      return bookmarkedItemRepository.findByUserEmail(email);
    } catch (RepositoryException e) {
      LOGGER.error("Error fetching bookmarks for user email {}: {}", email, e.getMessage());
      return List.of();
    }
  }

  /**
   * Checks if a user has bookmarked a specific item
   *
   * @param userId the ID of the user
   * @param itemId the ID of the item
   * @return true if the user has bookmarked the item, false otherwise
   * @throws IllegalArgumentException if userId or itemId is null
   */
  public boolean hasUserBookmarkedItem(Long userId, Long itemId) {
    if (userId == null || itemId == null) {
      LOGGER.error("Cannot check bookmark: userId or itemId is null");
    }

    try {
      return bookmarkedItemRepository.findByUserIdAndItemId(userId, itemId);
    } catch (RepositoryException e) {
      LOGGER.error("Error checking if user ID {} bookmarked item ID {}: {}",
          userId, itemId, e.getMessage());
      return false;
    }
  }
}
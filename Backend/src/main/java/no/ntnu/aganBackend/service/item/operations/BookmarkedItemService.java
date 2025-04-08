package no.ntnu.aganBackend.service.item.operations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.item.Bookmark;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.ItemNotFoundException;
import no.ntnu.aganBackend.persistence.repository.item.BookmarkedItemRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing bookmarks
 */
@Service
public class BookmarkedItemService {

  private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkedItemService.class);

  @Autowired
  private BookmarkedItemRepository bookmarkedItemRepository;
  @Autowired
  private ItemRepository itemRepository;
  @Autowired
  private UserRepository userRepository;
  @Autowired
  private NotificationRepository notificationRepository;
  @Autowired
  private ObjectMapper objectMapper;

  /**
   * Creates a new bookmark for a user and item
   *
   * @param userId the ID of the user
   * @param itemId the ID of the item
   * @return the created bookmark's ID
   */
  public Long createBookmark(Long userId, Long itemId) throws JsonProcessingException, ItemNotFoundException {
    LOGGER.info("Creating bookmark for user ID {} and item ID {}", userId, itemId);

    Bookmark bookmark = new Bookmark();
    User user = new User();
    user.setId(userId);
    Item item = itemRepository.getItemById(itemId);

    bookmark.setUser(user);
    bookmark.setItem(item);

    LOGGER.info("Buying item with ID: {}", itemId);
    try {
      Notification notification = new Notification();
      notification.setType("bookmark");
      notification.setTime(LocalDateTime.now());
      notification.setClickable(true);
      notification.setUnread(true);
      notification.setUser(userRepository.findUserById(item.getSeller().getId()));

      // Create notification data
      Map<String, Object> notificationData = new HashMap<>();

      notificationData.put("name", item.getName());
      notificationData.put("itemId", item.getId());
      notification.setData(objectMapper.writeValueAsString(notificationData));

      // Save notification
      notificationRepository.save(notification);
      return bookmarkedItemRepository.addBookmark(bookmark);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Deletes a bookmark by its ID
   *
   * @param bookmarkId the ID of the bookmark to delete
   * @return true if deletion was successful, false otherwise
   */
  public boolean deleteBookmark(Long bookmarkId) {
    LOGGER.info("Deleting bookmark with ID {}", bookmarkId);
    return bookmarkedItemRepository.removeBookmark(bookmarkId);
  }

  /**
   * Gets all bookmarks for a user by user ID
   *
   * @param userId the ID of the user
   * @return list of bookmarks belonging to the user
   */
  public List<Bookmark> getBookmarksByUserId(Long userId) {
    LOGGER.info("Fetching bookmarks for user with ID {}", userId);
    return bookmarkedItemRepository.findBookmarksByUserId(userId);
  }

  /**
   * Gets all bookmarks for a user by their email address
   *
   * @param email the email address of the user
   * @return list of bookmarks belonging to the user
   */
  public List<Bookmark> getBookmarksByUserEmail(String email) {
    LOGGER.info("Fetching bookmarks for user with email {}", email);
    return bookmarkedItemRepository.findByUserEmail(email);
  }

  /**
   * Checks if a user has bookmarked a specific item
   *
   * @param userId the ID of the user
   * @param itemId the ID of the item
   * @return true if the user has bookmarked the item, false otherwise
   */
  public boolean hasUserBookmarkedItem(Long userId, Long itemId) {
    return bookmarkedItemRepository.findByUserIdAndItemId(userId, itemId);
  }
}
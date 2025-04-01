package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Bookmark;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.BookmarkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing bookmarks
 */
@Service
public class BookmarkService {

  private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkService.class);

  @Autowired
  private BookmarkRepository bookmarkRepository;

  /**
   * Creates a new bookmark for a user and item
   *
   * @param userId the ID of the user
   * @param itemId the ID of the item
   * @return the created bookmark's ID
   */
  public Long createBookmark(Long userId, Long itemId) {
    LOGGER.info("Creating bookmark for user ID {} and item ID {}", userId, itemId);

    Bookmark bookmark = new Bookmark();
    User user = new User();
    user.setId(userId);
    Item item = new Item();
    item.setId(itemId);

    bookmark.setUser(user);
    bookmark.setItem(item);

    return bookmarkRepository.addBookmark(bookmark);
  }

  /**
   * Deletes a bookmark by its ID
   *
   * @param bookmarkId the ID of the bookmark to delete
   * @return true if deletion was successful, false otherwise
   */
  public boolean deleteBookmark(Long bookmarkId) {
    LOGGER.info("Deleting bookmark with ID {}", bookmarkId);
    return bookmarkRepository.removeBookmark(bookmarkId);
  }

  /**
   * Gets all bookmarks for a user by user ID
   *
   * @param userId the ID of the user
   * @return list of bookmarks belonging to the user
   */
  public List<Bookmark> getBookmarksByUserId(Long userId) {
    LOGGER.info("Fetching bookmarks for user with ID {}", userId);
    return bookmarkRepository.findBookmarksByUserId(userId);
  }

  /**
   * Gets all bookmarks for a user by their email address
   *
   * @param email the email address of the user
   * @return list of bookmarks belonging to the user
   */
  public List<Bookmark> getBookmarksByUserEmail(String email) {
    LOGGER.info("Fetching bookmarks for user with email {}", email);
    return bookmarkRepository.findByUserEmail(email);
  }

  /**
   * Checks if a user has bookmarked a specific item
   *
   * @param userId the ID of the user
   * @param itemId the ID of the item
   * @return true if the user has bookmarked the item, false otherwise
   */
  public boolean hasUserBookmarkedItem(Long userId, Long itemId) {
    List<Bookmark> userBookmarks = bookmarkRepository.findBookmarksByUserId(userId);
    return userBookmarks.stream()
            .anyMatch(bookmark -> bookmark.getItem().getId().equals(itemId));
  }
}
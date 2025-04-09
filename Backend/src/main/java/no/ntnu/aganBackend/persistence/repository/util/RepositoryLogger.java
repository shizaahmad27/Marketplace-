package no.ntnu.aganBackend.persistence.repository.util;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <h3>Repository Logger</h3>
 * Utility class for repository operation logging.
 * Centralizes logging logic for repository operations.
 */
public class RepositoryLogger {
    private static final Logger logger = LoggerFactory.getLogger(RepositoryLogger.class);

    /**
     * Logs item purchase operation results
     *
     * @param itemId the item ID
     * @param buyerId the buyer ID
     * @param rowsAffected number of rows affected by the operation
     */
    public static void logItemPurchase(Long itemId, Long buyerId, int rowsAffected) {
        if (rowsAffected > 0) {
            logger.info("Item with ID {} marked as sold to user {}", itemId, buyerId);
        } else {
            logger.warn("Failed to mark item with ID {} as sold: item may not be available or reserved", itemId);
        }
    }

    /**
     * Logs item update operation results
     */
    public static void logItemUpdate(Long itemId, int rowsAffected) {
        if (rowsAffected > 0) {
            logger.info("Updated item with ID: {}", itemId);
        } else {
            logger.warn("No changes made to item with ID: {}", itemId);
        }
    }

    /**
     * Logs item deletion operation results
     *
     * @param itemId the item ID
     * @param bookmarksDeleted number of bookmarks deleted
     * @param imagesDeleted number of images deleted
     * @param itemDeleted number of items deleted (0 or 1)
     */
    public static void logItemDeletion(Long itemId, int bookmarksDeleted, int imagesDeleted, int itemDeleted) {
        if (itemDeleted > 0) {
            logger.info("Item with ID {} deleted successfully along with {} bookmarks and {} images",
                    itemId, bookmarksDeleted, imagesDeleted);
        } else {
            logger.warn("Failed to delete item with ID {}: item not found", itemId);
        }
    }

    /**
     * Logs item update errors
     *
     * @param itemId the item ID
     * @param errorMessage the error message
     */
    public static void logItemUpdateError(Long itemId, String errorMessage) {
        logger.error("Failed to update item with ID {}: {}", itemId, errorMessage);
    }

    /**
     * Logs successful item creation
     *
     * @param itemId the ID of the created item
     */
    public static void logItemCreation(Long itemId) {
        logger.info("Item added with ID: {}", itemId);
    }

    /**
     * Logs item creation errors
     *
     * @param itemName the name of the item that failed to be created
     * @param errorMessage the error message
     */
    public static void logItemCreationError(String itemName, String errorMessage) {
        logger.error("Failed to add item '{}': {}", itemName, errorMessage);
    }

  /**
   * Logs details about an item being added
   *
   * @param item the item to log
   */
  public static void logItemDetails(Item item) {
    logger.info("Repository: adding item to database");
    logger.debug("Item details - name: {}, brief desc: {}, price: {}, category: {}, seller: {}",
            item.getName(), item.getBriefDescription(), item.getPrice(),
            item.getCategory().getId(), item.getSeller().getId());
  }

  /**
   * Logs profile picture update operation results
   *
   * @param userId the user ID
   * @param rowsAffected number of rows affected by the operation
   */
  public static void logProfilePictureUpdate(Long userId, int rowsAffected) {
      if (rowsAffected > 0) {
          logger.info("Profile picture data for user with id {} updated successfully", userId);
      } else {
          logger.warn("No user found with id {} to update profile picture data", userId);
      }
  }

  /**
   * Logs profile picture update errors
   *
   * @param userId the user ID
   * @param errorMessage the error message
   */
  public static void logProfilePictureUpdateError(Long userId, String errorMessage) {
      logger.error("Could not update profile picture data for user with id {}: {}", userId, errorMessage);
  }

  /**
   * Logs successful user creation
   *
   * @param email the email of the created user
   * @param userId the generated ID of the user
   */
  public static void logUserCreation(String email, Long userId) {
      logger.info("User with email {} is saved with ID {}!", email, userId);
  }

  /**
   * Logs user creation errors
   *
   * @param email the email of the user that failed to be created
   * @param errorMessage the error message
   */
  public static void logUserCreationError(String email, String errorMessage) {
      logger.error("Error saving user: {}: {}", email, errorMessage);
  }

    /**
     * Logs user not found errors
     *
     * @param id the ID of the user that was not found
     * @param message the error message
     */

    public static void logUserNotFound(Long id, String message) {
        logger.error("Could not find user with id: {}", id);

    }

    /**
     * Logs user update operation results
     *
     * @param user the user
     * */

    public static void checkIfUserIsNull(User user) {
        if (user == null || user.getId() == null) {
            logger.error("User or user ID is null");
        }
    }

/**
 * Logs user update errors related to database issues
 *
 * @param userId the user ID
 * @param errorMessage the error message
 */
public static void logUserUpdateDatabaseError(Long userId, String errorMessage) {
    logger.error("Database error updating user with id {}: {}", userId, errorMessage);
}

/**
 * Logs unexpected user update errors
 *
 * @param userId the user ID
 * @param errorMessage the error message
 */
public static void logUserUpdateUnexpectedError(Long userId, String errorMessage) {
    logger.error("Unexpected error updating user with id {}: {}", userId, errorMessage);
}

/**
 * Checks if user ID is null
 *
 * @param userId the user ID to check
 * @throws IllegalArgumentException if the user ID is null
 */
public static void checkIfUserIdIsNull(Long userId) {
    if (userId == null) {
        logger.error("User ID is null");
        throw new IllegalArgumentException("User ID cannot be null");
    }
}
/**
 * Logs when user to delete is not found
 *
 * @param userId the ID of the user that wasn't found
 */
public static void logUserDeletionNotFound(Long userId) {
    logger.warn("No user found with id {} to delete", userId);
}

    /**
     * Logs user deletion database errors
     * @param userId
     * @param errorMessage
     */

    public static void logUserDeletionDatabaseError(Long userId, String errorMessage) {
    logger.error("Database error deleting user with id {}: {}", userId, errorMessage);
}

/**
 * Logs user deletion errors
 *
 * @param userId the ID of the user that failed to be deleted
 * @param errorMessage the error message
 */
public static void logUserDeletionError(Long userId, String errorMessage) {
    logger.error("Could not delete user with id {}: {}", userId, errorMessage);
}

/**
 * Logs when user is not found by email
 *
 * @param email the email that wasn't found
 * @param errorMessage additional error details
 */
public static void logUserNotFoundByEmail(String email, String errorMessage) {
    logger.warn("No user found with email: {}", email);
}

/**
 * Logs general user query errors
 *
 * @param errorMessage the error message
 */
public static void logUserQueryError(String errorMessage) {
    logger.error("Error querying users: {}", errorMessage);
}



/**
 * Logs errors retrieving items by status
 *
 * @param status the item status
 * @param errorMessage the error message
 */
public static void logItemsByStatusError(Status status, String errorMessage) {
    logger.error("Error retrieving items with status {}: {}", status, errorMessage);
}

/**
 * Logs when an item is not found by ID
 *
 * @param itemId the ID of the item that wasn't found
 */
public static void logItemNotFound(Long itemId) {
    logger.warn("No item found with id: {}", itemId);
}

/**
 * Logs database errors when retrieving an item
 *
 * @param itemId the item ID
 * @param errorMessage the error message
 */
public static void logItemRetrievalError(Long itemId, String errorMessage) {
    logger.error("Database error when retrieving item with ID {}: {}", itemId, errorMessage);
}

/**
 * Logs search results
 *
 * @param count the number of items found
 * @param searchType the type of search (name, description, category)
 * @param searchTerm the search term used
 */
public static void logSearchResults(int count, String searchType, String searchTerm) {
    logger.info("Found {} items matching {} term: {}", count, searchType, searchTerm);
}

/**
 * Logs search errors
 *
 * @param searchType the type of search (name, description, category)
 * @param searchTerm the search term used
 * @param errorMessage the error message
 */
public static void logSearchError(String searchType, String searchTerm, String errorMessage) {
    logger.error("Error searching for items with {} term '{}': {}", searchType, searchTerm, errorMessage);
}

    /**
     * Logs custom query errors
     * @param sql the SQL query that caused the error
     * @param message  the error message
     */
    public static void logCustomQueryError(String sql, String message) {
        logger.error("Error executing custom query '{}': {}", sql, message);
    }

    /**
     * Logs successful message creation
     *
     * @param messageId the ID of the created message
     */
    public static void logMessageCreation(Long messageId) {
        logger.info("Message created successfully with ID: {}", messageId);
    }

    /**
     * Logs message creation error
     *
     * @param errorMessage the error message
     */
    public static void logMessageCreationError(String errorMessage) {
        logger.error("Error creating message: {}", errorMessage);
    }

    /**
     * Logs message details for debugging
     *
     * @param message the message being processed
     */
    public static void logMessageDetails(Message message) {
        logger.debug("Processing message: sender={}, receiver={}",
                message.getSender().getId(), message.getReceiver().getId());
    }

    /**
     * Logs when an invalid message is detected
     *
     * @param message the invalid message object (may be null)
     */
    public static void logInvalidMessage(Message message) {
        logger.error("Invalid message: {}", message);
    }

    /**
     * Logs when a message is not found by ID
     *
     * @param messageId the ID of the message that wasn't found
     */
    public static void logMessageNotFound(Long messageId) {
        logger.debug("Message not found with ID: {}", messageId);
    }

    /**
     * Logs database errors when retrieving a message
     *
     * @param messageId the message ID
     * @param errorMessage the error message
     */
    public static void logMessageRetrievalError(Long messageId, String errorMessage) {
        logger.error("Error retrieving message with ID {}: {}", messageId, errorMessage);
    }

    /**
     * Logs errors finding message by ID
     *
     * @param messageId the message ID
     * @param errorMessage the error message
     */
    public static void logFindMessageByIdError(Long messageId, String errorMessage) {
        logger.error("Error finding message by ID {}: {}", messageId, errorMessage);
    }

    /**
     * Logs invalid message update attempts
     *
     * @param message the message that failed validation
     */
    public static void logInvalidMessageUpdate(Message message) {
        logger.warn("Attempted to save null message or message with null ID");
    }

    /**
     * Logs message update errors
     *
     * @param messageId the message ID
     * @param errorMessage the error message
     */
    public static void logMessageUpdateError(Long messageId, String errorMessage) {
        logger.error("Error updating message with ID {}: {}", messageId, errorMessage);
    }

    /**
     * Logs successful message update
     *
     * @param messageId the message ID
     */
    public static void logMessageUpdateSuccess(Long messageId) {
        logger.debug("Successfully updated message with ID {}", messageId);
    }

    /**
     * Logs when searching for messages between users
     *
     * @param user1Id the ID of the first user
     * @param user2Id the ID of the second user
     */
    public static void logFindMessagesBetweenUsers(Long user1Id, Long user2Id) {
        logger.debug("Searching messages between users with IDs {} and {}", user1Id, user2Id);
    }

    /**
     * Logs errors when retrieving messages between users
     *
     * @param user1Id the ID of the first user
     * @param user2Id the ID of the second user
     * @param errorMessage the error message
     */
    public static void logFindMessagesBetweenUsersError(Long user1Id, Long user2Id, String errorMessage) {
        logger.error("Error retrieving messages between users {} and {}: {}", user1Id, user2Id, errorMessage);
    }

    /**
     * Logs when searching for unread messages
     *
     * @param senderId the ID of the sender
     * @param receiverId the ID of the receiver
     */
    public static void logFindUnreadMessages(Long senderId, Long receiverId) {
        logger.debug("Searching for unread messages from sender {} to receiver {}", senderId, receiverId);
    }

    /**
     * Logs errors when retrieving unread messages
     *
     * @param senderId the ID of the sender
     * @param receiverId the ID of the receiver
     * @param errorMessage the error message
     */
    public static void logFindUnreadMessagesError(Long senderId, Long receiverId, String errorMessage) {
        logger.error("Error retrieving unread messages from sender {} to receiver {}: {}",
                    senderId, receiverId, errorMessage);
    }

    /**
     * Logs when searching for conversation partners
     *
     * @param userId the ID of the user
     */
    public static void logFindConversationPartners(Long userId) {
        logger.debug("Finding conversation partners for user with ID {}", userId);
    }

    /**
     * Logs errors when retrieving conversation partners
     *
     * @param userId the ID of the user
     * @param errorMessage the error message
     */
    public static void logFindConversationPartnersError(Long userId, String errorMessage) {
        logger.error("Error finding conversation partners for user {}: {}", userId, errorMessage);
    }

    /**
     * Logs when a parameter is invalid (null or otherwise)
     *
     * @param message description of the invalid parameter
     */
    public static void logInvalidParameter(String message) {
        logger.error("Invalid parameter: {}", message);
    }

    /**
     * Logs when an entity is not found
     *
     * @param entityType the type of entity (user, item, category, etc.)
     * @param id the ID that wasn't found
     */
    public static void logEntityNotFound(String entityType, Long id) {
        logger.warn("No {} found with id: {}", entityType, id);
    }

    /**
     * Logs successful entity deletion
     *
     * @param entityType the type of entity (user, item, category, etc.)
     * @param id the ID of the deleted entity
     */
    public static void logEntityDeletion(String entityType, Long id) {
        logger.info("{} with id {} deleted successfully", entityType, id);
    }

    /**
     * Logs operation errors
     *
     * @param operation the operation that failed (update, delete, etc.)
     * @param id the ID of the affected entity
     * @param errorMessage the error message
     */
    public static void logOperationError(String operation, Long id, String errorMessage) {
        logger.error("Could not {} with id {}: {}", operation, id, errorMessage);
    }
    /**
     * Logs creation of a new entity.
     *
     * @param entityType the type of entity created
     * @param id the ID of the created entity
     * @param name the name or identifier of the created entity
     */
    public static void logEntityCreation(String entityType, Long id, String name) {
        logger.info("Created {} with ID {} and name '{}'", entityType, id, name);
    }

    /**
     * Logs entity update
     *
     * @param entityType the type of entity
     * @param id the ID of the entity
     * @param field the field that was updated
     * @param value the new value
     */
    public static void logEntityUpdate(String entityType, Long id, String field, String value) {
        logger.info("{} with id {} updated: {} = {}", entityType, id, field, value);
    }
/**
     * Logs general repository operations
     *
     * @param operationType the type of operation being performed
     * @param details additional details about the operation
     */
    public static void logOperation(String operationType, String details) {
        logger.info("Operation '{}': {}", operationType, details);
    }
}
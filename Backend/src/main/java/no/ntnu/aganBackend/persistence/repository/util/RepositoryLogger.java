package no.ntnu.aganBackend.persistence.repository.util;

import no.ntnu.aganBackend.model.entity.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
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
}
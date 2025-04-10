package no.ntnu.aganBackend.service.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.item.Location;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.item.LocationRepository;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

/**
 * <h3>Item Service</h3>
 *
 * Responsibility: Service class for handling business logic related to Items
 *
 * @see ItemRepository
 * @see LocationRepository
 * @see CategoryRepository
 * @see UserRepository
 * @see NotificationRepository
 *
 */

@Service
public class ItemService {

    /**
     * Logger for logging information and errors
     */

  private static final Logger LOGGER = LoggerFactory.getLogger(ItemService.class);

  /**
   * Item repository for accessing item data
   */

  @Autowired
  private ItemRepository itemRepository;

  /**
   * Location repository for accessing location data
   */

  @Autowired
  private LocationRepository locationRepository;

    /**
     * Category repository for accessing category data
     */

  @Autowired
  private CategoryRepository categoryRepository;

    /**
     * User repository for accessing user data
     */

  @Autowired
  private UserRepository userRepository;

    /**
     * Notification repository for accessing notification data
     */


  @Autowired
  private NotificationRepository notificationRepository;

    /**
     * ObjectMapper for converting objects to JSON
     */


  @Autowired
  private ObjectMapper objectMapper;

/**
   * Retrieves all items from the database.
   *
   * @return List of all items, or empty list if database error occurs
   */
  public List<Item> getAllItems() {
      try {
        return itemRepository.getAllItems();
      } catch (DataAccessException e) {
          LOGGER.error("Database error when retrieving all items: {}", e.getMessage(), e);
          return new ArrayList<>();
      }
  }

  /**
   * Deletes an item by its ID
   *
   * @param itemId the ID of the item to delete
   * @return true if item was successfully deleted, false otherwise
   */
  public boolean deleteItem(Long itemId) {
    try {
      return itemRepository.deleteItemAndChildRecords(itemId);
    } catch (DataAccessException e) {
      LOGGER.error("Database error when deleting item with ID {}: {}", itemId, e.getMessage(), e);
      return false;
    }
  }

/**
   * Processes the purchase of an item by a buyer.
   *
   * @param itemId the ID of the item to be purchased
   * @param buyerId the ID of the user buying the item
   * @return true if the purchase was successful, false otherwise
   * @throws NotFoundException if the item with the given ID is not found
   */
  public Boolean buyItem(Long itemId, Long buyerId) throws NotFoundException {
      try {
          Item item = itemRepository.getItemById(itemId);

          createSoldNotification(item);
          createBoughtNotification(item, buyerId);

          return itemRepository.buyItem(itemId, buyerId);
      } catch (Exception e) {
          LOGGER.error("Error during item purchase: {}", e.getMessage(), e);
          return false;
      }
  }

  /**
   * Creates and saves a notification for the seller about their item being sold.
   *
   * @param item the item that was sold
   * @throws Exception if there is an error creating the notification
   */
  private void createSoldNotification(Item item) throws Exception {
      User seller = userRepository.findUserById(item.getSeller().getId());
      Map<String, Object> notificationData = createNotificationData(item);
      createAndSaveNotification("sold", seller, notificationData);
  }

  /**
   * Creates and saves a notification for the buyer about their purchase.
   *
   * @param item the item that was bought
   * @param buyerId the ID of the buyer
   * @throws Exception if there is an error creating the notification
   */
  private void createBoughtNotification(Item item, Long buyerId) throws Exception {
      User buyer = userRepository.findUserById(buyerId);
      Map<String, Object> notificationData = createNotificationData(item);
      createAndSaveNotification("bought", buyer, notificationData);
  }

  /**
   * Creates notification data from an item.
   *
   * @param item the item to create notification data for
   * @return map containing the notification data
   */
  private Map<String, Object> createNotificationData(Item item) {
      Map<String, Object> notificationData = new HashMap<>();
      notificationData.put("name", item.getName());
      notificationData.put("itemId", item.getId());
      return notificationData;
  }

  /**
   * Creates and saves a notification.
   *
   * @param type the type of notification
   * @param user the user to receive the notification
   * @param data the data to include in the notification
   * @throws Exception if there is an error creating or saving the notification
   */
  private void createAndSaveNotification(String type, User user, Map<String, Object> data) throws Exception {
      Notification notification = new Notification();
      notification.setType(type);
      notification.setTime(LocalDateTime.now());
      notification.setClickable(true);
      notification.setUnread(true);
      notification.setUser(user);
      notification.setData(objectMapper.writeValueAsString(data));
      notificationRepository.save(notification);
  }

  /**
   * Updates an existing item in the database.
   *
   * @param item the item with updated information
   * @return true if item was successfully updated, false otherwise
   * @throws NotFoundException if the item does not exist in the database
   */
  public boolean updateItem(Item item) {
      try {
        return itemRepository.updateItem(item);
      } catch (NotFoundException e) {
          LOGGER.warn("Item with ID {} not found for update", item.getId());
          return false;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when updating item with ID {}: {}", item.getId(), e.getMessage(), e);
          return false;
      }
  }

  /**
   * Retrieves items by user ID from the database.
   *
   * @param userId the ID of the user whose items to retrieve
   * @return list of items owned by the user, or empty list if no items found or on error
   */

  // TODO: Write test
  public List<Item> getItemsByUserId(Long userId) {
      try {
        return itemRepository.getItemsByUserId(userId);
      } catch (DataAccessException e) {
          LOGGER.error("Database error when fetching items for user ID {}: {}", userId, e.getMessage(), e);
          return new ArrayList<>();
      }
  }

  /**
   * Retrieves an item by its ID from the database.
   *
   * @param id the ID of the item to retrieve
   * @return the item if found, null if the item doesn't exist or if a database error occurs
   */
  public Item getItemById(long id) {
      try {
        return itemRepository.getItemById(id);
      } catch (NotFoundException e) {
          LOGGER.info("Item with ID {} not found: {}", id, e.getMessage());
          return null;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when retrieving item with ID {}: {}", id, e.getMessage(), e);
          return null;
      }
  }

  /**
 * Finds items by seller ID
 *
 * @param sellerId the ID of the seller
 * @return list of items sold by the specified seller
 */
public List<Item> getItemsBySellerId(Long sellerId) {
    try {
      String sql = "SELECT * FROM items WHERE seller_id = ?";
      return itemRepository.getItemsByQuery(sql, sellerId);
    } catch (DataAccessException e) {
        LOGGER.error("Database error when fetching items for seller ID {}: {}", sellerId, e.getMessage(), e);
        return new ArrayList<>();
    }
}

  /**
   * Finds items by category ID
   *
   * @param categoryId the ID of the category
   * @return list of items in the specified category
   */
  public List<Item> getItemsByCategoryId(Long categoryId) {
    try {
          String sql = "SELECT * FROM items WHERE category_id = ?";
          return itemRepository.getItemsByQuery(sql, categoryId);
      } catch (DataAccessException e) {
          LOGGER.error("Database error when fetching items for category ID {}: {}", categoryId, e.getMessage(), e);
          return new ArrayList<>();
      }
  }

  /**
   * Finds items by location ID
   *
   * @param locationId the ID of the location
   * @return list of items at the specified location
   */
  public List<Item> getItemsByLocationId(Long locationId) {
      try {
          String sql = "SELECT * FROM items WHERE location_id = ?";
        return itemRepository.getItemsByQuery(sql, locationId);
      } catch (DataAccessException e) {
          LOGGER.error("Database error when fetching items for location ID {}: {}", locationId, e.getMessage(), e);
          return new ArrayList<>();
      }
  }

  /**
   * Searches for items by name (partial match)
   *
   * @param searchTerm the search term to match against item names
   * @return list of items matching the search term
   */
  public List<Item> searchItemsByName(String searchTerm) {
      try {
          List<Map<String, Object>> results = itemRepository.findItemsByNameMatch(searchTerm);
          List<Item> items = new ArrayList<>();

          for (Map<String, Object> result : results) {
              long itemId = ((Number) result.get("id")).longValue();
              items.add(getItemById(itemId));
          }
          return items;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when searching items with term {}: {}", searchTerm, e.getMessage(), e);
          return new ArrayList<>();
      }
  }

    /**
     * Adds a new item to the database.
     *
     * @param item the item to be added
     * @return the ID of the newly created item, or null if the operation failed
     */
    public Long addItem(Item item) {
      try {
        Location location =
            locationRepository.findLocationById(locationRepository.save(item.getLocation()));
        item.setLocation(location);

        Category category = categoryRepository.findCategoryById(item.getCategory().getId());
        item.setCategory(category);

        User seller = userRepository.findUserById(item.getSeller().getId());
        item.setSeller(seller);

        item.setId(itemRepository.addItem(item));
        LOGGER.info("Added item with ID: {}", item.getId());

        return item.getId();
      } catch (DataAccessException e) {
        LOGGER.error("Database error when adding item {}: {}", item.getName(), e.getMessage(), e);
        return null;
      } catch (Exception e) {
        LOGGER.error("Unexpected error when adding item {}: {}", item.getName(), e.getMessage(), e);
        return null;
      }
    }


   /**
   * Marks an item as sold by setting a buyer and updating status
   *
   * @param itemId  the ID of the item
   * @param buyerId the ID of the buyer
   * @return true if the item was successfully marked as sold, false otherwise
   */
  public boolean markItemAsSold(Long itemId, Long buyerId) {
      try {
        return itemRepository.markItemAsSold(itemId, buyerId);
      } catch (DataAccessException e) {
          LOGGER.error("Database error when marking item ID {} as sold: {}", itemId, e.getMessage(), e);
          return false;
      } catch (Exception e) {
          LOGGER.error("Unexpected error when marking item ID {} as sold: {}", itemId, e.getMessage(), e);
          return false;
      }
  }

  /**
   * Gets all reserved items
   *
   * @return list of reserved items, empty list if no items found or on error
   */
  public List<Item> getReservedItems() {
      try {
        return getItemsByStatus(Status.RESERVED);
      } catch (Exception e) {
          LOGGER.error("Error fetching reserved items: {}", e.getMessage(), e);
          return new ArrayList<>();
      }
  }

  /**
   * Gets all items with a specific status
   *
   * @param status the status to filter by
   * @return list of items with the specified status, empty list if none found or on error
   */
  public List<Item> getItemsByStatus(Status status) {
      try {
        return itemRepository.getItemsByStatus(status);
      } catch (DataAccessException e) {
          LOGGER.error("Database error when fetching items with status {}: {}", status, e.getMessage(), e);
          return new ArrayList<>();
      } catch (Exception e) {
          LOGGER.error("Unexpected error when fetching items with status {}: {}", status, e.getMessage(), e);
          return new ArrayList<>();
      }
  }

  /**
   * Gets all available items
   *
   * @return list of available items, empty list if none found or on error
   */
  public List<Item> getAvailableItems() {
      try {
        return getItemsByStatus(Status.AVAILABLE);
      } catch (Exception e) {
          LOGGER.error("Error fetching available items: {}", e.getMessage(), e);
          return new ArrayList<>();
      }
  }

  /**
   * Gets all sold items
   *
   * @return list of sold items, empty list if none found or on error
   */
  public List<Item> getSoldItems() {
      try {
        return getItemsByStatus(Status.SOLD);
      } catch (Exception e) {
          LOGGER.error("Error fetching sold items: {}", e.getMessage(), e);
          return new ArrayList<>();
      }
  }
}

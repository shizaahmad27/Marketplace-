package no.ntnu.aganBackend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.model.Notification;
import no.ntnu.aganBackend.model.Status;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.LocationRepository;
import no.ntnu.aganBackend.persistence.repository.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class for handling business logic related to Items
 */
@Service
public class ItemService {

  private static final Logger LOGGER = LoggerFactory.getLogger(ItemService.class);

  @Autowired
  private ItemRepository itemRepository;

  @Autowired
  private LocationRepository locationRepository;
  @Autowired
  private CategoryRepository categoryRepository;
  @Autowired
  private UserRepository userRepository;
  @Autowired
  private NotificationRepository notificationRepository;
  @Autowired
  private ObjectMapper objectMapper;


  /**
   * Retrieves all items from the database
   *
   * @return List of all items
   */
  public List<Item> getAllItems() {
    LOGGER.info("Fetching all items");
    return itemRepository.getAllItems();
  }

  /**
   * Deletes an item by its ID
   *
   * @param itemId the ID of the item to delete
   * @return true if item was successfully deleted, false otherwise
   */
  public boolean deleteItem(Long itemId) {
    LOGGER.info("Deleting item with ID: {}", itemId);
    return itemRepository.deleteItemAndChildRecords(itemId);
  }

  public Boolean buyItem(Long itemId, Long buyerId) {
    LOGGER.info("Buying item with ID: {}", itemId);
    Item item = itemRepository.getItemById(itemId);
    try {
      Notification soldNotification = new Notification();
      soldNotification.setType("sold");
      soldNotification.setTime(LocalDateTime.now());
      soldNotification.setClickable(true);
      soldNotification.setUnread(true);
      soldNotification.setUser(userRepository.findUserById(item.getSeller().getId()));

      // Create notification data
      Map<String, Object> notificationData = new HashMap<>();
      notificationData.put("name", item.getName());
      notificationData.put("itemId", item.getId());
      soldNotification.setData(objectMapper.writeValueAsString(notificationData));

      // Save notification
      notificationRepository.save(soldNotification);

      Notification boughtNotification = new Notification();
        boughtNotification.setType("bought");
        boughtNotification.setTime(LocalDateTime.now());
        boughtNotification.setClickable(true);
        boughtNotification.setUnread(true);
        boughtNotification.setUser(userRepository.findUserById(buyerId));

        // Create notification data
        Map<String, Object> boughtNotificationData = new HashMap<>();
        boughtNotificationData.put("name", item.getName());
        boughtNotificationData.put("itemId", item.getId());
        boughtNotification.setData(objectMapper.writeValueAsString(boughtNotificationData));

        // Save notification
        notificationRepository.save(boughtNotification);

      return itemRepository.buyItem(itemId, buyerId);
    } catch (Exception e) {
      LOGGER.error("Error during item purchase: {}", e.getMessage(), e);
      return false;
    }

  }

  /**
   * Updates an existing item in the database
   *
   * @param item the item with updated information
   * @return true if item was successfully updated, false otherwise
   */
  public boolean updateItem(Item item) {
    if (item == null || item.getId() == null) {
      LOGGER.error("Cannot update item: item or item ID is null");
      return false;
    }

    LOGGER.info("Updating item with ID: {}", item.getId());
    return itemRepository.updateItem(item);
  }

  /**
   * Finds an item by its ID
   *
   * @param itemId the ID of the item
   * @return the item if found, null otherwise
   */

  public Item getItemById(Long itemId) {
    LOGGER.info("Fetching item with ID: {}", itemId);
    return itemRepository.getItemById(itemId);
  }

  /**
   * Finds items by seller ID
   *
   * @param sellerId the ID of the seller
   * @return list of items sold by the specified seller
   */
  public List<Item> getItemsBySellerId(Long sellerId) {
    LOGGER.info("Fetching items for seller ID: {}", sellerId);
    List<Item> allItems = itemRepository.getAllItems();
    return allItems.stream()
        .filter(item -> item.getSeller().getId().equals(sellerId))
        .toList();
  }

  /**
   * Finds items by category ID
   *
   * @param categoryId the ID of the category
   * @return list of items in the specified category
   */
  public List<Item> getItemsByCategoryId(Long categoryId) {
    LOGGER.info("Fetching items for category ID: {}", categoryId);
    List<Item> allItems = itemRepository.getAllItems();
    return allItems.stream()
        .filter(item -> item.getCategory().getId().equals(categoryId))
        .toList();
  }

  /**
   * Finds items by location ID
   *
   * @param locationId the ID of the location
   * @return list of items at the specified location
   */
  public List<Item> getItemsByLocationId(Long locationId) {
    LOGGER.info("Fetching items for location ID: {}", locationId);
    List<Item> allItems = itemRepository.getAllItems();
    return allItems.stream()
        .filter(item -> item.getLocation().getId().equals(locationId))
        .toList();
  }

  /**
   * Searches for items by name (partial match)
   *
   * @param searchTerm the search term to match against item names
   * @return list of items matching the search term
   */
  public List<Item> searchItemsByName(String searchTerm) {
    LOGGER.info("Searching items with term: {}", searchTerm);
    List<Item> allItems = itemRepository.getAllItems();
    return allItems.stream()
        .filter(item -> item.getName().toLowerCase().contains(searchTerm.toLowerCase()))
        .toList();
  }

  /**
   * Adds a new item to the database.
   *
   * @param item the item to be added
   * @return true if the item was successfully added, false otherwise
   */
  public Long addItem(Item item) {
    // Save location first
    Location location =
        locationRepository.findLocationById(locationRepository.save(item.getLocation()));
    item.setLocation(location);

    // Verify category exists
    Category category = categoryRepository.findCategoryById(item.getCategory().getId());
    item.setCategory(category);

    // Verify seller exists
    User seller = userRepository.findUserById(item.getSeller().getId());
    item.setSeller(seller);

    item.setId(itemRepository.addItem(item));
    LOGGER.info("Added item with ID: {}", item.getId());

    return item.getId();
  }

  /**
   * Reserves an item for a user
   *
   * @param itemId the ID of the item to reserve
   * @param userId the ID of the user reserving the item
   * @return true if the item was successfully reserved, false otherwise
   */
  public boolean reserveItem(Long itemId, Long userId) {
    Item item = itemRepository.getItemById(itemId);
    try {
      Notification notification = new Notification();
      notification.setType("reserved");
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

      LOGGER.info("Reserving item ID {} for user ID {}", itemId, userId);
      return itemRepository.reserveItem(itemId, userId);
    } catch (Exception e) {
      LOGGER.error("Error during item reservation: {}", e.getMessage(), e);
      return false;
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
    LOGGER.info("Marking item ID {} as sold to buyer ID {}", itemId, buyerId);
    return itemRepository.markItemAsSold(itemId, buyerId);
  }

  /**
   * Cancels a reservation for an item
   *
   * @param itemId the ID of the item
   * @return true if the reservation was successfully canceled, false otherwise
   */
  public boolean cancelReservation(Long itemId) {
    LOGGER.info("Canceling reservation for item ID {}", itemId);
    return itemRepository.cancelReservation(itemId);
  }

  /**
   * Gets all items with a specific status
   *
   * @param status the status to filter by
   * @return list of items with the specified status
   */
  public List<Item> getItemsByStatus(Status status) {
    LOGGER.info("Fetching items with status: {}", status);
    return itemRepository.getItemsByStatus(status);
  }

  /**
   * Gets all available items
   *
   * @return list of available items
   */
  public List<Item> getAvailableItems() {
    LOGGER.info("Fetching all available items");
    return getItemsByStatus(Status.AVAILABLE);
  }

  /**
   * Gets all reserved items
   *
   * @return list of reserved items
   */
  public List<Item> getReservedItems() {
    LOGGER.info("Fetching all reserved items");
    return getItemsByStatus(Status.RESERVED);
  }

  /**
   * Gets all sold items
   *
   * @return list of sold items
   */
  public List<Item> getSoldItems() {
    LOGGER.info("Fetching all sold items");
    return getItemsByStatus(Status.SOLD);
  }

  /**
   * Retrieves the seller of a specific item.
   *
   * @param itemId the ID of the item
   * @return the User who is selling the item, or null if the item doesn't exist
   */
  public User getItemSeller(Long itemId) {
    Item item = itemRepository.getItemById(itemId);
    return item != null ? item.getSeller() : null;
  }


}

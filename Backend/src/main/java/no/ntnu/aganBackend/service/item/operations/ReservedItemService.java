package no.ntnu.aganBackend.service.item.operations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.item.ReservedItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.service.item.ItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <h3>Reserved Item Service</h3>
 *
 * <p>This service provides functionality to reserve items for users, cancel reservations,
 * and manage the notification process when items are reserved.</p>
 *
 * Responsibility: Handles business logic related to item reservations
 *
 * @see no.ntnu.aganBackend.model.entity.item.Item
 * @see no.ntnu.aganBackend.persistence.repository.item.ReservedItemRepository
 * @see no.ntnu.aganBackend.persistence.repository.item.ItemRepository
 * @see no.ntnu.aganBackend.service.item.ItemService
 */
@Service
public class ReservedItemService {

  /**
   * Logger for tracking service operations and errors.
   * Note: Currently using ItemService class for logger name.
   */
  private static final Logger LOGGER = LoggerFactory.getLogger(ItemService.class);

  /**
   * Repository for accessing and managing item data in the database.
   */
  @Autowired
  private ItemRepository itemRepository;

  /**
   * Repository for handling reservation-specific operations on items.
   */
  @Autowired
  private ReservedItemRepository reservedItemRepository;

  /**
   * Repository for accessing and managing user data in the database.
   */
  @Autowired
  private UserRepository userRepository;

  /**
   * Repository for creating and managing notifications in the system.
   */
  @Autowired
  private NotificationRepository notificationRepository;

  /**
   * JSON mapper for serializing and deserializing notification data.
   */
  @Autowired
  private ObjectMapper objectMapper;
  /**
 * Reserves an item for a user.
 * <p>
 * This method reserves an item for a specific user and sends a notification to the item's seller.
 *
 * @param itemId the ID of the item to reserve
 * @param userId the ID of the user reserving the item
 * @return true if the item was successfully reserved, false otherwise
 * @throws IllegalArgumentException if itemId or userId is null
 * @throws NotFoundException if the item or user doesn't exist
 */
public boolean reserveItem(Long itemId, Long userId) throws NotFoundException {
    if (itemId == null || userId == null) {
        LOGGER.error("Cannot reserve item: Item ID or User ID is null");
        return false;
    }

    Item item = itemRepository.getItemById(itemId);
    if (item == null) {
        throw new NotFoundException("Item with ID " + itemId + " not found");
    }

    try {
        if (userRepository.findUserById(userId) == null) {
            throw new NotFoundException("User with ID " + userId + " not found");
        }

      reservedNotification(userId, item);

      boolean reserved = reservedItemRepository.reserveItem(itemId, userId);
        if (reserved) {
            LOGGER.info("Successfully reserved item ID {} for user ID {}", itemId, userId);
        } else {
            LOGGER.warn("Could not reserve item ID {} for user ID {}: Item may not be available", itemId, userId);
        }
        return reserved;
    } catch (RepositoryException e) {
        LOGGER.error("Database error when reserving item ID {} for user ID {}: {}", itemId, userId, e.getMessage());
        return false;
    } catch (Exception e) {
        LOGGER.error("Unexpected error during item reservation: {}", e.getMessage(), e);
        return false;
    }
}


/**
 * Creates and saves a notification for the item seller when an item is reserved.
 * <p>
 * This method creates a notification with reservation details including the item name,
 * item ID, and buyer ID. The notification is marked as clickable and unread, and is
 * then saved to the notification repository.
 *
 * @param userId the ID of the user who reserved the item
 * @param item the item that was reserved
 * @throws JsonProcessingException if there is an error serializing the notification data
 */

  private void reservedNotification(Long userId, Item item) throws JsonProcessingException {
    Notification notification = new Notification();
    notification.setType("reserved");
    notification.setTime(LocalDateTime.now());
    notification.setClickable(true);
    notification.setUnread(true);
    notification.setUser(userRepository.findUserById(item.getSeller().getId()));

    Map<String, Object> notificationData = new HashMap<>();
    notificationData.put("name", item.getName());
    notificationData.put("itemId", item.getId());
    notificationData.put("buyerId", userId);
    notification.setData(objectMapper.writeValueAsString(notificationData));

    notificationRepository.save(notification);
  }

/**
 * Cancels a reservation for an item, making it available again
 *
 * @param itemId the ID of the item
 * @return true if the reservation was successfully canceled, false otherwise
 */
public boolean cancelReservation(Long itemId) {
    if (itemId == null) {
        LOGGER.error("Cannot cancel reservation: Item ID is null");
        return false;
    }

    try {
      return reservedItemRepository.cancelReservation(itemId);
    } catch (RepositoryException e) {
        LOGGER.error("Database error when canceling reservation for item ID {}: {}", itemId, e.getMessage());
        return false;
    } catch (Exception e) {
        LOGGER.error("Unexpected error during reservation cancellation: {}", e.getMessage(), e);
        return false;
    }
}

}

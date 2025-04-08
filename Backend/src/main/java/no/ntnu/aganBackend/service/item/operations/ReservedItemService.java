package no.ntnu.aganBackend.service.item.operations;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.persistence.exceptions.ItemNotFoundException;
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

@Service
public class ReservedItemService {

  private static final Logger LOGGER = LoggerFactory.getLogger(ItemService.class);


  @Autowired ItemService itemService;
  @Autowired
  private ItemRepository itemRepository;

  @Autowired
  private ReservedItemRepository reservedItemRepository;

  @Autowired
  private UserRepository userRepository;
  @Autowired
  private NotificationRepository notificationRepository;
  @Autowired
  private ObjectMapper objectMapper;

  /**
   * Reserves an item for a user
   *
   * @param itemId the ID of the item to reserve
   * @param userId the ID of the user reserving the item
   * @return true if the item was successfully reserved, false otherwise
   */
  public boolean reserveItem(Long itemId, Long userId) throws ItemNotFoundException {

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
      return reservedItemRepository.reserveItem(itemId, userId);
    } catch (Exception e) {
      LOGGER.error("Error during item reservation: {}", e.getMessage(), e);
      return false;
    }

  }

  @Operation(summary = "Get reserved items", description = "Returns a list of all reserved items")
  @GetMapping("/reserved")
  public ResponseEntity<List<Item>> getReservedItems() {
    List<Item> items = itemService.getReservedItems();
    return ResponseEntity.ok(items);
  }

  /**
   * Cancels a reservation for an item
   *
   * @param itemId the ID of the item
   * @return true if the reservation was successfully canceled, false otherwise
   */

  public boolean cancelReservation(Long itemId) {
    LOGGER.info("Canceling reservation for item ID {}", itemId);
    return reservedItemRepository.cancelReservation(itemId);
  }


}

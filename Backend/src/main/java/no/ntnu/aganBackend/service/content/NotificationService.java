package no.ntnu.aganBackend.service.content;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.notification.NotificationDTO;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * <h3>Notification Service</h3>
 *
 * <p>
 * Service responsible for notification management, including retrieving notifications
 * for users, marking notifications as read, and creating new notifications.
 * <p>
 *
 * @see Notification
 * @see NotificationRepository
 * @see UserRepository
 * @see NotificationDTO
 * @see UserRepository
 * @see User
 * @see ObjectMapper
 */

/**
 * <h3>Notification Service</h3>
 *
 * <p>This service provides functionality to create, retrieve, and update notifications
 * for users across the system. It handles message notifications, item-related notifications,
 * and other system events that require user awareness.</p>
 * <p>
 * Responsibility: Centralizes notification logic
 *
 * @see no.ntnu.aganBackend.model.entity.content.Notification
 * @see no.ntnu.aganBackend.persistence.repository.content.NotificationRepository
 * @see no.ntnu.aganBackend.persistence.dto.notification.NotificationDTO
 * @see no.ntnu.aganBackend.persistence.repository.user.UserRepository
 * @see no.ntnu.aganBackend.model.entity.user.User
 */

@Service
public class NotificationService {

  /**
   * Logger for this service to record operational information and errors.
   */
  private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

  /**
   * Repository for performing CRUD operations on notification entities.
   */
  @Autowired
  private NotificationRepository notificationRepository;

  /**
   * Repository for retrieving user information.
   */
  @Autowired
  private UserRepository userRepository;

  /**
   * JSON object mapper for serializing and deserializing notification data.
   */
  @Autowired
  private ObjectMapper objectMapper;

  /**
   * Retrieves all notifications for the currently authenticated user, ordered by time (newest first).
   * <p>
   * This method gets the current user from the security context, fetches their notifications
   * from the repository, and converts them to DTOs for presentation.</p>
   *
   * @return a list of notification DTOs for the current user
   */

  public List<NotificationDTO> getNotificationsForCurrentUser() {
    User currentUser = getCurrentUser();
    try {
      List<Notification> notifications =
          notificationRepository.findByUserIdOrderByTimeDesc(currentUser.getId());

      return notifications.stream()
          .map(this::convertToDTO)
          .collect(Collectors.toList());
    } catch (IllegalArgumentException e) {
      logger.error("Invalid parameter error when retrieving notifications: {}", e.getMessage());
      return List.of();
    } catch (DataAccessException e) {
      logger.error("Database error when retrieving notifications: {}", e.getMessage());
      return List.of();
    }
  }

  /**
   * Marks a notification as read if it belongs to the current user.
   * <p>
   * This method checks if the notification exists and belongs to the current user
   * before marking it as read. Any errors from the repository layer are caught and logged.
   *
   * @param notificationId the ID of the notification to mark as read
   */
  public void markAsRead(Long notificationId) {
    User currentUser = getCurrentUser();

    try {
      Optional<Notification> notification = notificationRepository.findById(notificationId);

      if (notification.isPresent() &&
          notification.get().getUser().getId().equals(currentUser.getId())) {
        try {
          Notification n = notification.get();
          n.setUnread(false);
          notificationRepository.save(n);
          logger.info("Notification with ID {} marked as read", notificationId);
        } catch (IllegalArgumentException e) {
          logger.error("Invalid parameter error when saving notification: {}", e.getMessage());
        } catch (DataAccessException e) {
          logger.error("Database error when saving notification: {}", e.getMessage());
        }
      } else {
        logger.info(
            "Cannot mark notification {} as read - not found or does not belong to current user",
            notificationId);
      }
    } catch (IllegalArgumentException e) {
      logger.error("Invalid parameter error when finding notification: {}", e.getMessage());
    } catch (DataAccessException e) {
      logger.error("Database error when finding notification: {}", e.getMessage());
    }
  }

  /**
   * Creates a new message notification for the specified receiver.
   * <p>
   * This method creates a notification entity for a message and saves it to the database.
   * It handles any errors that might occur during creation by logging them.
   *
   * @param receiverId the ID of the user receiving the notification
   * @param senderName the name of the user sending the message
   */
  public void createMessageNotification(Long receiverId, String senderName) {
    try {
      Optional<User> receiverOpt = Optional.ofNullable(userRepository.findUserById(receiverId));
      if (receiverOpt.isEmpty()) {
        logger.warn("Cannot create notification: Recipient with ID {} not found", receiverId);
        return;
      }

      User receiver = receiverOpt.get();
      Map<String, Object> notificationData = new HashMap<>();
      notificationData.put("name", senderName);

      try {
        Notification notification = new Notification();
        notification.setType("message");
        notification.setTime(LocalDateTime.now());
        notification.setClickable(true);
        notification.setUnread(true);
        notification.setUser(receiver);
        notification.setData(objectMapper.writeValueAsString(notificationData));

        notificationRepository.save(notification);
      } catch (IllegalArgumentException e) {
        logger.error("Invalid parameter error when creating notification: {}", e.getMessage());
      } catch (DataAccessException e) {
        logger.error("Database error when saving notification: {}", e.getMessage());
      }
    } catch (Exception e) {
      logger.error("Unexpected error creating message notification: {}", e.getMessage());
    }
  }

  /**
   * Creates a new rating notification for the specified receiver.
   * <p>
   * This method creates a notification entity for a message and saves it to the database.
   * It handles any errors that might occur during creation by logging them.
   *
   * @param receiverId the ID of the user receiving the notification
   */
  public void createRatingNotification(Long receiverId, String senderName, int rating) {
    try {
      Optional<User> receiverOpt = Optional.ofNullable(userRepository.findUserById(receiverId));
      if (receiverOpt.isEmpty()) {
        logger.warn("Cannot create notification: Recipient with ID {} not found", receiverId);
        return;
      }

      User receiver = receiverOpt.get();
      Map<String, Object> notificationData = new HashMap<>();
      notificationData.put("name", senderName);
      notificationData.put("rating", rating);
      try {
        Notification notification = new Notification();
        notification.setType("rating");
        notification.setTime(LocalDateTime.now());
        notification.setClickable(false);
        notification.setUnread(true);
        notification.setUser(receiver);
        notification.setData(objectMapper.writeValueAsString(notificationData));

        notificationRepository.save(notification);
      } catch (IllegalArgumentException e) {
        logger.error("Invalid parameter error when creating notification: {}", e.getMessage());
      } catch (DataAccessException e) {
        logger.error("Database error when saving notification: {}", e.getMessage());
      }
    } catch (Exception e) {
      logger.error("Unexpected error creating message notification: {}", e.getMessage());
    }
  }

  /**
   * Converts a Notification entity to a NotificationDTO.
   *
   * @param notification the notification entity to convert
   * @return the corresponding DTO representation
   */
  private NotificationDTO convertToDTO(Notification notification) {
    NotificationDTO dto = new NotificationDTO();
    setBasicProperties(notification, dto);
    setDataField(notification, dto);
    return dto;
  }

  /**
   * Sets the basic properties of the DTO from the notification entity.
   *
   * @param notification the source entity
   * @param dto          the target DTO
   */
  private void setBasicProperties(Notification notification, NotificationDTO dto) {
    dto.setId(notification.getId());
    dto.setType(notification.getType());
    dto.setTime(notification.getTime());
    dto.setClickable(notification.isClickable());
    dto.setUnread(notification.isUnread());
  }

  /**
   * Sets the data field of the DTO by parsing the JSON data from the notification.
   *
   * @param notification the source entity
   * @param dto          the target DTO
   */
  private void setDataField(Notification notification, NotificationDTO dto) {
    try {
      if (notification.getData() != null) {
        String data = notification.getData().trim();

        if (isJsonData(data)) {
          dto.setData(parseJsonData(data));
        } else {
          dto.setData(wrapNonJsonData(notification.getData()));
        }
      } else {
        dto.setData(new HashMap<>());
      }
    } catch (Exception e) {
      logger.error("Error parsing notification data: {}", e.getMessage());
      dto.setData(createFallbackData(notification.getData()));
    }
  }

  /**
   * Checks if the string appears to be valid JSON.
   *
   * @param data the string to check
   * @return true if the string starts with '{' or '[', false otherwise
   */
  private boolean isJsonData(String data) {
    return data.startsWith("{") || data.startsWith("[");
  }

  /**
   * Parses the JSON string into a Map.
   *
   * @param data the JSON string to parse
   * @return the parsed Map
   * @throws Exception if parsing fails
   */
  @SuppressWarnings("unchecked")
  private Map<String, Object> parseJsonData(String data) throws Exception {
    return objectMapper.readValue(data, Map.class);
  }

  /**
   * Wraps non-JSON data in a simple data structure.
   *
   * @param data the non-JSON string
   * @return a Map containing the original data under the "content" key
   */
  private Map<String, Object> wrapNonJsonData(String data) {
    Map<String, Object> wrappedData = new HashMap<>();
    wrappedData.put("content", data);
    return wrappedData;
  }

  /**
   * Creates fallback data for when parsing fails.
   *
   * @param originalData the original data string
   * @return a Map containing error information
   */
  private Map<String, Object> createFallbackData(String originalData) {
    Map<String, Object> errorData = new HashMap<>();
    errorData.put("error", "Could not parse notification data");
    if (originalData != null) {
      errorData.put("original_content",
          originalData.substring(0, Math.min(50, originalData.length())) + "...");
    } else {
      errorData.put("original_content", null);
    }
    return errorData;
  }

  /**
   * Retrieves the currently authenticated user from the security context.
   * <p>
   * This method extracts the username from the security context and uses it to
   * find the corresponding user in the database.
   *
   * @return the current authenticated user
   * @throws IllegalStateException if no user is authenticated or the user cannot be found
   */
  private User getCurrentUser() {
    try {
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();
      String username = auth.getName();
      return userRepository.findUserByEmail(username);
    } catch (Exception e) {
      logger.error("Error retrieving current user: {}", e.getMessage());
    }
    return null;
  }

}
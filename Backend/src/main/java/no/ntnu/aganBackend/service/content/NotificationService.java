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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

  @Autowired
  private NotificationRepository notificationRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private ObjectMapper objectMapper;

  public List<NotificationDTO> getNotificationsForCurrentUser() {
    User currentUser = getCurrentUser();
    List<Notification> notifications =
        notificationRepository.findByUserIdOrderByTimeDesc(currentUser.getId());

    return notifications.stream()
        .map(this::convertToDTO)
        .collect(Collectors.toList());
  }

  public void markAsRead(Long notificationId) {
    User currentUser = getCurrentUser();
    Optional<Notification> notification = notificationRepository.findById(notificationId);

    if (notification.isPresent() &&
        notification.get().getUser().getId().equals(currentUser.getId())) {
      Notification n = notification.get();
      n.setUnread(false);
      notificationRepository.save(n);
    }
  }

  public void createMessageNotification(Long receiverId, String senderName) {
    Optional<User> receiverOpt = Optional.ofNullable(userRepository.findUserById(receiverId));
    if (receiverOpt.isEmpty()) {
      return;
    }

    User receiver = receiverOpt.get();

    // Create notification data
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
    } catch (Exception e) {
      // Log the error
      e.printStackTrace();
    }
  }

  /**
   * Converts a NotificationDTO to a Notification entity
   */
// Updated method to safely parse notification data
  private NotificationDTO convertToDTO(Notification notification) {
    NotificationDTO dto = new NotificationDTO();
    dto.setId(notification.getId());
    dto.setType(notification.getType());
    dto.setTime(notification.getTime());
    dto.setClickable(notification.isClickable());
    dto.setUnread(notification.isUnread());

    // Parse JSON data
    try {
      if (notification.getData() != null) {
        String data = notification.getData().trim();

        // Check if it's valid JSON before trying to parse
        if (data.startsWith("{") || data.startsWith("[")) {
          @SuppressWarnings("unchecked")
          Map<String, Object> parsedData = objectMapper.readValue(data, Map.class);
          dto.setData(parsedData);
        } else {
          // Handle non-JSON data by wrapping it in a simple data structure
          Map<String, Object> wrappedData = new HashMap<>();
          wrappedData.put("content", notification.getData());
          dto.setData(wrappedData);

          // Log a warning for debugging
          System.out.println("Found non-JSON data in notification: " + notification.getId());
        }
      } else {
        dto.setData(new HashMap<>());
      }
    } catch (Exception e) {
      // Instead of printing stack trace which can flood logs, log a more concise message
      System.err.println("Error parsing notification data for ID " + notification.getId() + ": " + e.getMessage());

      // Provide a fallback data map instead of letting the exception propagate
      Map<String, Object> errorData = new HashMap<>();
      errorData.put("error", "Could not parse notification data");
      errorData.put("original_content", notification.getData() != null ?
          notification.getData().substring(0, Math.min(50, notification.getData().length())) + "..." : null);
      dto.setData(errorData);
    }

    return dto;
  }

  private User getCurrentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth.getName();
    return userRepository.findUserByEmail(username);

  }
}
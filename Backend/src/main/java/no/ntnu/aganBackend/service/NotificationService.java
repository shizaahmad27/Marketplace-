package no.ntnu.aganBackend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import no.ntnu.aganBackend.persistence.dto.NotificationDTO;
import no.ntnu.aganBackend.model.Notification;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
        List<Notification> notifications = notificationRepository.findByUserIdOrderByTimeDesc(currentUser.getId());

        return notifications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public void markAsRead(Long notificationId) {
        User currentUser = getCurrentUser();
        Optional<Notification> notification = notificationRepository.findById(notificationId);

        if (notification.isPresent() && notification.get().getUser().getId().equals(currentUser.getId())) {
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
                @SuppressWarnings("unchecked")
                Map<String, Object> data = objectMapper.readValue(notification.getData(), Map.class);
                dto.setData(data);
            }
        } catch (Exception e) {
            e.printStackTrace();
            dto.setData(new HashMap<>());
        }

        return dto;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findUserByEmail(username);

    }
}
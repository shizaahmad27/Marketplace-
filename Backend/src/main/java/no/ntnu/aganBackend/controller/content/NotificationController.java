package no.ntnu.aganBackend.controller.content;

import no.ntnu.aganBackend.persistence.dto.notification.MessageNotificationRequest;
import no.ntnu.aganBackend.persistence.dto.notification.NotificationDTO;
import no.ntnu.aganBackend.service.content.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("NotificationController")
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public List<NotificationDTO> getUserNotifications() {
        return notificationService.getNotificationsForCurrentUser();
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/send")
    public ResponseEntity<?> createMessageNotification(@RequestBody MessageNotificationRequest request) {
        notificationService.createMessageNotification(
            request.getReceiverId(),
            request.getSenderName()
        );
        return ResponseEntity.ok().build();
    }
}
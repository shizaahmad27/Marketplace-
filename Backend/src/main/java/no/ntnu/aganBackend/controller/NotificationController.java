package no.ntnu.aganBackend.controller;

import no.ntnu.aganBackend.persistence.dto.MessageNotificationRequest;
import no.ntnu.aganBackend.persistence.dto.NotificationDTO;
import no.ntnu.aganBackend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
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

    @PostMapping("/message")
    public ResponseEntity<?> createMessageNotification(@RequestBody MessageNotificationRequest request) {
        notificationService.createMessageNotification(
            request.getReceiverId(),
            request.getSenderName()
        );
        return ResponseEntity.ok().build();
    }
}
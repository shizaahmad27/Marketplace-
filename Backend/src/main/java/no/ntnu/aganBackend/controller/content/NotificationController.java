    package no.ntnu.aganBackend.controller.content;

    import io.swagger.v3.oas.annotations.Operation;
    import io.swagger.v3.oas.annotations.responses.ApiResponse;
    import io.swagger.v3.oas.annotations.responses.ApiResponses;
    import io.swagger.v3.oas.annotations.tags.Tag;
    import java.util.List;
    import no.ntnu.aganBackend.persistence.dto.notification.MessageNotificationRequest;
    import no.ntnu.aganBackend.persistence.dto.notification.NotificationDTO;
    import no.ntnu.aganBackend.service.content.NotificationService;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    @Tag(name = "Notifications", description = "Endpoints for managing user notifications")
    @RestController
    @RequestMapping("/api/notifications")
    public class NotificationController {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @Operation(summary = "Get user notifications", description = "Retrieves all notifications for the current user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved notifications")
    })
    @GetMapping
    public List<NotificationDTO> getUserNotifications() {
        LOGGER.info("Retrieving notifications for current user");
        return notificationService.getNotificationsForCurrentUser();
    }

    @Operation(summary = "Mark notification as read", description = "Updates a notification's status to read")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification marked as read successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to mark notification as read")
    })
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        LOGGER.info("Marking notification {} as read", id);
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Send message notification", description = "Creates a new message notification for a user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Notification created successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to create notification")
    })
    @PostMapping("/send")
    public ResponseEntity<?> createMessageNotification(@RequestBody MessageNotificationRequest request) {
        LOGGER.info("Creating message notification from {} to user ID: {}",
                request.getSenderName(), request.getReceiverId());
        notificationService.createMessageNotification(
            request.getReceiverId(),
            request.getSenderName()
        );
        return ResponseEntity.ok().build();
    }
    }
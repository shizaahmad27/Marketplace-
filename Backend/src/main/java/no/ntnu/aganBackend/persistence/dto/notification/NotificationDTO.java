package no.ntnu.aganBackend.persistence.dto.notification;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * <h3>NotificationDTO</h3>
 * <p>Data Transfer Object that carries notification information from server to client.</p>
 *
 * Responsibility: Encapsulates notification data to be transferred between application layers.
 *
 * @see {@code Notification} The entity class this DTO is mapped from
 * @see {@code NotificationController} The controller that processes this DTO
 * @see {@code NotificationService} The service that handles business logic with this DTO
 */
@Data
public class NotificationDTO {
    /**
     * The unique identifier of the notification.
     */
    private Long id;

    /**
     * The type of notification (e.g., "message", "alert", "update").
     * Used to determine how the notification should be displayed and processed.
     */
    private String type;

    /**
     * The timestamp when the notification was created.
     */
    private LocalDateTime time;

    /**
     * Indicates whether the notification can be clicked to navigate to related content.
     */
    private boolean clickable;

    /**
     * Indicates whether the notification has been read by the user.
     */
    private boolean unread;

    /**
     * Additional data associated with the notification in key-value format.
     * This can contain various pieces of information depending on the notification type.
     */
    private Map<String, Object> data; // Parsed JSON data
}
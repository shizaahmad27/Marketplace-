package no.ntnu.aganBackend.persistence.dto.notification;

import lombok.Data;

/**
 * <h3>MessageNotificationRequest</h3>
 * <p>Data Transfer Object that carries information needed to create a message notification.</p>
 *
 * Responsibility: Encapsulates the minimal data required to notify a user about a new message.
 *
 */
@Data
public class MessageNotificationRequest {
  /**
   * The ID of the user who will receive the message notification.
   * This identifies the target user in the system.
   */
  private Long receiverId;

  /**
   * The display name of the user who sent the message.
   * This is used to show in the notification who sent the message.
   */
  private String senderName;
}
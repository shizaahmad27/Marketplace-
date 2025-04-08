package no.ntnu.aganBackend.persistence.dto.notification;

import lombok.Data;

@Data
public class MessageNotificationRequest {
  private Long receiverId;
  private String senderName;
}

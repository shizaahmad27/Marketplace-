package no.ntnu.aganBackend.persistence.dto.notification;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class NotificationDTO {
    private Long id;
    private String type;
    private LocalDateTime time;
    private boolean clickable;
    private boolean unread;
    private Map<String, Object> data; // Parsed JSON data
}


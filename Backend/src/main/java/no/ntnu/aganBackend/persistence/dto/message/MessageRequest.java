package no.ntnu.aganBackend.persistence.dto.message;

/**
 * Purpose: Simple request object for creating a new message
 * Direction: Client → Server
 * Usage: Used when the frontend wants to send a new message
 * Content: Only the minimal required information (receiverId and message content)
 */
public class MessageRequest {
    private Long receiverId;  // Changed from recipientId
    private String message;
    private Long itemId;

    // Getters and setters
    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }
}
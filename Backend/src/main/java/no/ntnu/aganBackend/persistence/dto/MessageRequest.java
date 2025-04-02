package no.ntnu.aganBackend.persistence.dto;

public class MessageRequest {
    private Long recipientId;
    private String message;

    // Getters and setters
    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
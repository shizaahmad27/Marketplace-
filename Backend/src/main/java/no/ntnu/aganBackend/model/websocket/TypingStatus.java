// File: TypingStatus.java
package no.ntnu.aganBackend.model.websocket;

public class TypingStatus {
  private Long senderId;
  private Long receiverId;
  private Long itemId;
  private boolean typing;

  // Constructors
  public TypingStatus() {
  }

  public TypingStatus(Long senderId, Long receiverId, Long itemId, boolean typing) {
    this.senderId = senderId;
    this.receiverId = receiverId;
    this.itemId = itemId;
    this.typing = typing;
  }

  // Getters and Setters
  public Long getSenderId() {
    return senderId;
  }

  public void setSenderId(Long senderId) {
    this.senderId = senderId;
  }

  public Long getReceiverId() {
    return receiverId;
  }

  public void setReceiverId(Long receiverId) {
    this.receiverId = receiverId;
  }

  public Long getItemId() {
    return itemId;
  }

  public void setItemId(Long itemId) {
    this.itemId = itemId;
  }

  public boolean isTyping() {
    return typing;
  }

  public void setTyping(boolean typing) {
    this.typing = typing;
  }
}
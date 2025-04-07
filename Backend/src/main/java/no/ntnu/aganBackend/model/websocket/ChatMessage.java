// File: ChatMessage.java
package no.ntnu.aganBackend.model.websocket;

import java.util.Date;

public class ChatMessage {
  private Long id;
  private Long senderId;
  private Long receiverId;
  private String content;
  private Date timestamp;
  private boolean read;
  private Long itemId;

  // Constructors
  public ChatMessage() {
  }

  public ChatMessage(Long id, Long senderId, Long receiverId, String content,
                     Date timestamp, boolean read, Long itemId) {
    this.id = id;
    this.senderId = senderId;
    this.receiverId = receiverId;
    this.content = content;
    this.timestamp = timestamp;
    this.read = read;
    this.itemId = itemId;
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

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

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public Date getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(Date timestamp) {
    this.timestamp = timestamp;
  }

  public boolean isRead() {
    return read;
  }

  public void setRead(boolean read) {
    this.read = read;
  }

  public Long getItemId() {
    return itemId;
  }

  public void setItemId(Long itemId) {
    this.itemId = itemId;
  }
}
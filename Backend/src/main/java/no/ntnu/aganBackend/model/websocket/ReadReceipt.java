// File: ReadReceipt.java
package no.ntnu.aganBackend.model.websocket;

public class ReadReceipt {
  private Long messageId;
  private Long readerId;

  // Constructors
  public ReadReceipt() {
  }

  public ReadReceipt(Long messageId, Long readerId) {
    this.messageId = messageId;
    this.readerId = readerId;
  }

  // Getters and Setters
  public Long getMessageId() {
    return messageId;
  }

  public void setMessageId(Long messageId) {
    this.messageId = messageId;
  }

  public Long getReaderId() {
    return readerId;
  }

  public void setReaderId(Long readerId) {
    this.readerId = readerId;
  }
}
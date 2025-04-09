package no.ntnu.aganBackend.persistence.dto.message;

/**
 * Purpose: Data transfer object that represents conversation metadata without full message history
 * Direction: Server → Client
 * Usage: Used to send conversation information to the frontend without including all messages
 * Content: Essential information needed to display a conversation in the list view
 */
public class ConversationMetadataDTO {
  private Long userId;
  private String userName;
  private Long itemId;
  private String itemName;
  private MessageDTO lastMessage;
  private int unreadCount;
  private String conversationKey;

  // Getters and setters
  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public Long getItemId() {
    return itemId;
  }

  public void setItemId(Long itemId) {
    this.itemId = itemId;
  }

  public String getItemName() {
    return itemName;
  }

  public void setItemName(String itemName) {
    this.itemName = itemName;
  }

  public MessageDTO getLastMessage() {
    return lastMessage;
  }

  public void setLastMessage(MessageDTO lastMessage) {
    this.lastMessage = lastMessage;
  }

  public int getUnreadCount() {
    return unreadCount;
  }

  public void setUnreadCount(int unreadCount) {
    this.unreadCount = unreadCount;
  }

  public String getConversationKey() {
    return conversationKey;
  }

  public void setConversationKey(String conversationKey) {
    this.conversationKey = conversationKey;
  }
}
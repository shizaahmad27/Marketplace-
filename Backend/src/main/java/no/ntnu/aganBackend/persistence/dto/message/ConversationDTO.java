package no.ntnu.aganBackend.persistence.dto.message;

import java.util.List;

/**
 * Purpose: Grouping messages between two users with metadata
 * Direction: Server → Client
 * Usage: Used to display conversation lists and message threads
 * Content: Grouped messages plus conversation-level information (unread count, last message, other user's info)
 */
public class ConversationDTO {
    private Long userId;
    private String userName;
    private List<MessageDTO> messages;
    private int unreadCount;
    private MessageDTO lastMessage;
    private Long itemId;
    private String itemName; // Added field for item name
    private String conversationKey; // Composite key for identifying conversations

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

    public List<MessageDTO> getMessages() {
        return messages;
    }

    public void setMessages(List<MessageDTO> messages) {
        this.messages = messages;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }

    public MessageDTO getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(MessageDTO lastMessage) {
        this.lastMessage = lastMessage;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    // New getters and setters for the added fields
    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getConversationKey() {
        return conversationKey;
    }

    public void setConversationKey(String conversationKey) {
        this.conversationKey = conversationKey;
    }

    /**
     * Generates a conversation key based on user ID and item ID
     * This creates a unique identifier for conversations about specific items
     */
    public void generateConversationKey() {
        this.conversationKey = "user_" + userId + "_item_" + (itemId != null ? itemId : "null");
    }
}
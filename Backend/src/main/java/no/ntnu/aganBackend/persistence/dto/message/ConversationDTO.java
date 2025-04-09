package no.ntnu.aganBackend.persistence.dto.message;

import lombok.Data;
import java.util.List;

/**
 * <h3>ConversationDTO</h3>
 * <p>Data Transfer Object that represents a conversation between two users with complete metadata.</p>
 *
 * Responsibility: Encapsulates grouped messages and conversation-level information for display in the client.
 *
 * @see {@code Message} The entity class related to the messages in this conversation
 * @see {@code MessageDTO} The DTO for individual messages contained in this conversation
 * @see {@code MessageController} The controller that processes this DTO
 * @see {@code MessageService} The service that handles business logic with this DTO
 */
@Data
public class ConversationDTO {
    /**
     * The ID of the other user in the conversation.
     */
    private Long userId;

    /**
     * The display name of the other user in the conversation.
     */
    private String userName;

    /**
     * The list of messages in the conversation.
     */
    private List<MessageDTO> messages;

    /**
     * The number of unread messages in this conversation.
     */
    private int unreadCount;

    /**
     * The most recent message in the conversation.
     */
    private MessageDTO lastMessage;

    /**
     * The ID of the item this conversation is about, if any.
     */
    private Long itemId;

    /**
     * The name of the item this conversation is about, if any.
     */
    private String itemName;

    /**
     * A unique identifier for the conversation, typically constructed from user and item IDs.
     */
    private String conversationKey;

    /**
     * Generates a conversation key based on user ID and item ID.
     * This creates a unique identifier for conversations about specific items.
     */
    public void generateConversationKey() {
        this.conversationKey = "user_" + userId + "_item_" + (itemId != null ? itemId : "null");
    }
}
package no.ntnu.aganBackend.service.message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationDTO;
import no.ntnu.aganBackend.persistence.dto.message.ConversationMetadataDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.repository.message.MessageRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * <h3>Message Service</h3>
 *
 * <p>This service handles operations related to messaging between users,
 * including sending messages, retrieving conversations, and marking messages as seen.</p>
 *
 * Responsibility: Handles business logic related to messaging
 *
 * @see no.ntnu.aganBackend.model.entity.message.Message
 * @see no.ntnu.aganBackend.persistence.repository.message.MessageRepository
 * @see no.ntnu.aganBackend.persistence.repository.user.UserRepository
 */


@Service
public class MessageService {

  private static final Logger logger = LoggerFactory.getLogger(MessageService.class);

  @Autowired
  private MessageRepository messageRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private SimpMessagingTemplate messagingTemplate;

  /**
   * Send a message between users
   *
   * @param message the message to send
   * @return true if sent successfully, false otherwise
   */
  public boolean sendMessage(Message message) {
    try {
      Long messageId = messageRepository.addMessage(message);
      return messageId != null;
    } catch (IllegalArgumentException e) {
      logger.error("Invalid message data: {}", e.getMessage());
      return false;
    } catch (DataAccessException e) {
      logger.error("Database error sending message: {}", e.getMessage());
      return false;
    }
  }

  public List<ConversationMetadataDTO> getConversationsMetadataForUser(Long userId) {
    return messageRepository.getUniqueConversationsForUser(userId);
  }



  public Map<String, Object> getPaginatedMessages(Long currentUserId, Long otherUserId,
                                                  Long itemId, int page, int limit) {
    int offset = (page - 1) * limit;

    int totalCount = messageRepository.countMessagesByUserIdsAndItemId(
        currentUserId, otherUserId, itemId);

    List<Message> messages = messageRepository.findMessagesByUserIdsAndItemIdPaginated(
        currentUserId, otherUserId, itemId, offset, limit);

    List<MessageDTO> messageDTOs = messages.stream()
        .map(message -> {
          MessageDTO dto = new MessageDTO();
          dto.setId(message.getId());
          dto.setSenderId(message.getSender().getId());
          dto.setReceiverId(message.getReceiver().getId());
          dto.setSenderName(
              message.getSender().getFirstname() + " " + message.getSender().getLastname());
          dto.setReceiverName(
              message.getReceiver().getFirstname() + " " + message.getReceiver().getLastname());
          dto.setContent(message.getMessage());
          dto.setTimestamp(message.getTimestamp().toString());
          dto.setRead(message.isSeen());
          dto.setItemId(message.getItemId());
          return dto;
        })
        .collect(Collectors.toList());

    Map<String, Object> result = new HashMap<>();
    result.put("messages", messageDTOs);
    result.put("page", page);
    result.put("limit", limit);
    result.put("totalCount", totalCount);
    result.put("totalPages", (int) Math.ceil((double) totalCount / limit));

    return result;
  }


  /**
   * Get messages between two users
   */
  public List<Message> getMessagesBetween(String senderEmail, String receiverEmail) {
    User sender = userRepository.findUserByEmail(senderEmail);
    User receiver = userRepository.findUserByEmail(receiverEmail);

    if (sender == null || receiver == null) {
      return new ArrayList<>();
    }

    return messageRepository.findMessagesBetweenUsers(sender.getId(), receiver.getId());
  }

  /**
   * Get messages between two users as DTOs
   */
  public List<MessageDTO> getMessagesBetweenAsDTO(String currentUserEmail, String otherUserEmail) {
    List<Message> messages = getMessagesBetween(currentUserEmail, otherUserEmail);

    User currentUser = userRepository.findUserByEmail(currentUserEmail);
    User otherUser = userRepository.findUserByEmail(otherUserEmail);

    return messages.stream().map(message -> {
      MessageDTO dto = new MessageDTO();
      dto.setId(message.getId());
      dto.setSenderId(message.getSender().getId());
      dto.setReceiverId(message.getReceiver().getId());

      if (message.getSender().getId().equals(currentUser.getId())) {
        dto.setSenderName(currentUser.getFirstname() + " " + currentUser.getLastname());
        dto.setReceiverName(otherUser.getFirstname() + " " + otherUser.getLastname());
      } else {
        dto.setSenderName(otherUser.getFirstname() + " " + otherUser.getLastname());
        dto.setReceiverName(currentUser.getFirstname() + " " + currentUser.getLastname());
      }

      dto.setContent(message.getMessage());
      dto.setTimestamp(message.getTimestamp().toString());
      dto.setRead(message.isSeen());
      dto.setItemId(message.getItemId());
      return dto;
    }).collect(Collectors.toList());
  }

  /**
   * Mark messages as seen
   *
   * @param senderEmail   the email of the message sender
   * @param receiverEmail the email of the message receiver
   */
  public void markMessagesAsSeen(String senderEmail, String receiverEmail) {
    try {
      User sender = userRepository.findUserByEmail(senderEmail);
      User receiver = userRepository.findUserByEmail(receiverEmail);

      if (sender == null || receiver == null) {
        logger.warn("Cannot mark messages as seen: sender or receiver not found");
        return;
      }

      try {
        List<Message> unreadMessages = messageRepository.findUnreadMessagesFromSenderToReceiver(
            sender.getId(), receiver.getId());

        int markedCount = 0;
        for (Message message : unreadMessages) {
          message.setSeen(true);
          try {
            boolean updated = messageRepository.save(message);
            if (updated) {
              markedCount++;
              messagingTemplate.convertAndSendToUser(
                  sender.getEmail(),
                  "/queue/read-receipts",
                  Collections.singletonMap("messageId", message.getId())
              );
            }
          } catch (DataAccessException e) {
            logger.error("Error updating message {}: {}", message.getId(), e.getMessage());
          }
        }

        logger.debug("Marked {} messages as seen from {} to {}",
            markedCount, senderEmail, receiverEmail);
      } catch (IllegalArgumentException | DataAccessException e) {
        logger.error("Error retrieving unread messages: {}", e.getMessage());
      }
    } catch (Exception e) {
      logger.error("Unexpected error marking messages as seen: {}", e.getMessage());
    }
  }

  /**
   * Mark a single message as read
   *
   * @param messageId ID of the message to mark as read
   * @param readerId  ID of the user marking the message as read
   * @return true if message was successfully marked as read, false otherwise
   */
  public boolean markMessageAsRead(Long messageId, Long readerId) {
    try {
      Optional<Message> messageOpt = messageRepository.findById(messageId);
      Message message = messageOpt.get();

      message.setSeen(true);
      boolean updated = messageRepository.save(message);

      if (updated) {
        messagingTemplate.convertAndSendToUser(
            message.getSender().getEmail(),
            "/queue/read-receipts",
            Collections.singletonMap("messageId", messageId)
        );

        return true;
      } else {
        logger.warn("Failed to update message {} read status", messageId);
        return false;
      }
    } catch (DataAccessException e) {
      logger.error("Database error marking message {} as read: {}", messageId, e.getMessage());
      return false;
    } catch (Exception e) {
      logger.error("Unexpected error marking message {} as read: {}", messageId, e.getMessage());
      return false;
    }
  }

  /**
   * Get conversations for a user
   *
   * @param userId the ID of the user
   * @return list of conversation DTOs
   * @throws IllegalArgumentException if userId is null
   */

  public List<ConversationDTO> getConversationsForUser(Long userId) {
    try {
      List<Object[]> conversationUsers = messageRepository.findDistinctConversationPartners(userId);
      Map<Long, Map<Long, ConversationDTO>> conversationsByUserAndItem = new HashMap<>();

      for (Object[] userData : conversationUsers) {
        processConversationPartner(userId, userData, conversationsByUserAndItem);
      }

      return flattenAndSortConversations(conversationsByUserAndItem);
    } catch (DataAccessException e) {
      logger.error("Error retrieving conversations for user {}: {}", userId, e.getMessage());
      throw e;
    }
  }

  /**
   * Processes a conversation partner for the current user and organizes their messages.
   * <p>
   * This method retrieves all messages between the current user and the other user,
   * then groups them by item ID (if applicable), and creates conversation DTOs.
   *
   * @param userId        the ID of the current user
   * @param userData      array containing [otherUserId, firstName, lastName] of the conversation partner
   * @param conversations map to store conversation data, organized by user ID and item ID
   * @throws DataAccessException if there's a database error retrieving messages
   */

  private void processConversationPartner(Long userId, Object[] userData,
                                          Map<Long, Map<Long, ConversationDTO>> conversations) {
    Long otherUserId = (Long) userData[0];
    String firstName = (String) userData[1];
    String lastName = (String) userData[2];
    String fullName = firstName + " " + lastName;

    List<Message> messages = messageRepository.findMessagesBetweenUsers(userId, otherUserId);
    Map<Long, List<Message>> messagesByItem = groupMessagesByItem(messages);

    for (Map.Entry<Long, List<Message>> entry : messagesByItem.entrySet()) {
      Long itemId = entry.getKey();
      List<Message> itemMessages = entry.getValue();

      createAndStoreConversation(userId, otherUserId, fullName, itemId, itemMessages,
          conversations);
    }
  }

  /**
   * Groups messages by the item they're related to.
   * <p>
   * Messages are grouped by their itemId. Messages without an itemId are
   * collected separately and assigned to a special key (0L).
   *
   * @param messages list of messages to group
   * @return a map where keys are item IDs and values are lists of messages related to each item
   */

  private Map<Long, List<Message>> groupMessagesByItem(List<Message> messages) {
    Map<Long, List<Message>> messagesByItem = messages.stream()
        .filter(m -> m.getItemId() != null)
        .collect(Collectors.groupingBy(Message::getItemId));

    List<Message> messagesWithoutItem = messages.stream()
        .filter(m -> m.getItemId() == null)
        .collect(Collectors.toList());

    if (!messagesWithoutItem.isEmpty()) {
      messagesByItem.put(0L, messagesWithoutItem);
    }

    return messagesByItem;
  }


  /**
   * Creates a conversation DTO and stores it in the conversations map.
   * <p>
   * This method creates a conversation DTO for a specific user and item combination,
   * calculates unread message count, and organizes the conversation data.
   * If no messages exist or the last message can't be determined, no conversation is created.
   *
   * @param userId        the ID of the current user
   * @param otherUserId   the ID of the other user in the conversation
   * @param otherUserName the name of the other user
   * @param itemId        the ID of the item related to this conversation (0L for general conversations)
   * @param messages      the list of messages in this conversation
   * @param conversations the map to store the created conversation
   */

  private void createAndStoreConversation(Long userId, Long otherUserId, String otherUserName,
                                          Long itemId, List<Message> messages,
                                          Map<Long, Map<Long, ConversationDTO>> conversations) {
    Message lastMessage = messages.stream()
        .max(Comparator.comparing(Message::getTimestamp))
        .orElse(null);

    if (lastMessage == null) {
      return;
    }

    long unreadCount = messages.stream()
        .filter(m -> !m.isSeen() && m.getReceiver().getId().equals(userId))
        .count();

    List<MessageDTO> messageDTOs = convertToMessageDTOs(messages, userId, otherUserName);
    MessageDTO lastMessageDTO = messageDTOs.stream()
        .max(Comparator.comparing(m -> m.getTimestamp()))
        .orElse(null);

    ConversationDTO conversation = createConversationDTO(otherUserId, otherUserName,
        itemId, unreadCount,
        messageDTOs, lastMessageDTO);

    storeConversation(otherUserId, itemId, conversation, conversations);
  }


  /**
   * Converts a list of Message entities to MessageDTO objects.
   * <p>
   * This method handles the conversion of Message entities to DTOs, including
   * setting sender and receiver names appropriately based on the current user.
   *
   * @param messages      the list of Message entities to convert
   * @param userId        the ID of the current user, used to determine message direction
   * @param otherUserName the name of the other user in the conversation
   * @return a list of MessageDTO objects representing the messages
   */

  private List<MessageDTO> convertToMessageDTOs(List<Message> messages, Long userId,
                                                String otherUserName) {
    return messages.stream().map(message -> {
      MessageDTO dto = new MessageDTO();
      dto.setId(message.getId());
      dto.setSenderId(message.getSender().getId());
      dto.setReceiverId(message.getReceiver().getId());
      dto.setContent(message.getMessage());
      dto.setTimestamp(message.getTimestamp().toString());
      dto.setRead(message.isSeen());
      dto.setItemId(message.getItemId());

      boolean fromCurrentUser = message.getSender().getId().equals(userId);
      if (fromCurrentUser) {
        dto.setSenderName("You");
        dto.setReceiverName(otherUserName);
      } else {
        dto.setSenderName(otherUserName);
        dto.setReceiverName("You");
      }

      return dto;
    }).collect(Collectors.toList());
  }

  /**
   * Creates a new ConversationDTO with the provided data.
   * <p>
   * This method assembles a ConversationDTO with user information, message data,
   * unread count, and the last message for preview purposes.
   *
   * @param userId      the ID of the other user in the conversation
   * @param userName    the name of the other user
   * @param itemId      the ID of the item this conversation is about (null for general conversations)
   * @param unreadCount the number of unread messages in this conversation
   * @param messages    the list of messages in this conversation
   * @param lastMessage the most recent message in the conversation
   * @return a fully populated ConversationDTO
   */

  private ConversationDTO createConversationDTO(Long userId, String userName, Long itemId,
                                                long unreadCount, List<MessageDTO> messages,
                                                MessageDTO lastMessage) {
    ConversationDTO dto = new ConversationDTO();
    dto.setUserId(userId);
    dto.setUserName(userName);
    dto.setUnreadCount((int) unreadCount);
    dto.setItemId(itemId == 0L ? null : itemId);
    dto.setMessages(messages);
    dto.setLastMessage(lastMessage);
    return dto;
  }

  /**
   * Stores a conversation in the nested map structure.
   * <p>
   * This method organizes conversations by user ID and item ID in a nested map structure,
   * creating the necessary maps if they don't exist.
   *
   * @param userId        the ID of the user this conversation is with
   * @param itemId        the ID of the item this conversation is about
   * @param conversation  the ConversationDTO to store
   * @param conversations the nested map structure to store the conversation in
   */

  private void storeConversation(Long userId, Long itemId, ConversationDTO conversation,
                                 Map<Long, Map<Long, ConversationDTO>> conversations) {
    if (conversations.containsKey(userId)) {
      conversations.get(userId).put(itemId, conversation);
    } else {
      Map<Long, ConversationDTO> itemMap = new HashMap<>();
      itemMap.put(itemId, conversation);
      conversations.put(userId, itemMap);
    }
  }

  /**
   * Flattens the nested conversation maps and sorts conversations by timestamp.
   * <p>
   * This method transforms the nested map structure (user ID → item ID → conversation)
   * into a flat list of conversations, then sorts them by the timestamp of the last
   * message in descending order (newest first).
   *
   * @param conversations the nested map of conversations to flatten and sort
   * @return a sorted list of ConversationDTO objects
   */

  private List<ConversationDTO> flattenAndSortConversations(
      Map<Long, Map<Long, ConversationDTO>> conversations) {
    List<ConversationDTO> result = new ArrayList<>();
    for (Map<Long, ConversationDTO> itemMap : conversations.values()) {
      result.addAll(itemMap.values());
    }

    result.sort((a, b) -> {
      if (a.getLastMessage() == null && b.getLastMessage() == null) {
        return 0;
      }
      if (a.getLastMessage() == null) {
        return 1;
      }
      if (b.getLastMessage() == null) {
        return -1;
      }

      return b.getLastMessage().getTimestamp().compareTo(a.getLastMessage().getTimestamp());
    });

    return result;
  }
}
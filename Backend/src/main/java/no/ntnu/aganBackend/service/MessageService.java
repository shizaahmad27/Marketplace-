package no.ntnu.aganBackend.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationDTO;
import no.ntnu.aganBackend.persistence.dto.message.ConversationMetadataDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.repository.MessageRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageService {

  @Autowired
  private MessageRepository messageRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private SimpMessagingTemplate messagingTemplate;

  /**
   * Send a message between users
   */
  public boolean sendMessage(Message message) {
    try {
      messageRepository.addMessage(message);
      return true;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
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

  public Map<String, Object> getPaginatedMessages(Long currentUserId, Long otherUserId,
                                                  Long itemId, int page, int limit) {
    // Calculate offset
    int offset = (page - 1) * limit;

    // Get total count
    int totalCount = messageRepository.countMessagesByUserIdsAndItemId(
        currentUserId, otherUserId, itemId);

    // Get messages for this page
    List<Message> messages = messageRepository.findMessagesByUserIdsAndItemIdPaginated(
        currentUserId, otherUserId, itemId, offset, limit);

    // Convert to DTOs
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

    // Create result map
    Map<String, Object> result = new HashMap<>();
    result.put("messages", messageDTOs);
    result.put("page", page);
    result.put("limit", limit);
    result.put("totalCount", totalCount);
    result.put("totalPages", (int) Math.ceil((double) totalCount / limit));

    return result;
  }

  /**
   * Get messages between two users as DTOs
   */
  public List<MessageDTO> getMessagesBetweenAsDTO(String currentUserEmail, String otherUserEmail) {
    List<Message> messages = getMessagesBetween(currentUserEmail, otherUserEmail);

    // Get user details once to avoid repeated lookups
    User currentUser = userRepository.findUserByEmail(currentUserEmail);
    User otherUser = userRepository.findUserByEmail(otherUserEmail);

    return messages.stream().map(message -> {
      MessageDTO dto = new MessageDTO();
      dto.setId(message.getId());
      dto.setSenderId(message.getSender().getId());
      dto.setReceiverId(message.getReceiver().getId());

      // Set names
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
   */
  public void markMessagesAsSeen(String senderEmail, String receiverEmail) {
    User sender = userRepository.findUserByEmail(senderEmail);
    User receiver = userRepository.findUserByEmail(receiverEmail);

    if (sender != null && receiver != null) {
      List<Message> unreadMessages = messageRepository.findUnreadMessagesFromSenderToReceiver(
          sender.getId(), receiver.getId());

      for (Message message : unreadMessages) {
        message.setSeen(true);
        messageRepository.save(message);

        // Notify the sender that their message was read
        messagingTemplate.convertAndSendToUser(
            sender.getEmail(),
            "/queue/read-receipts",
            Collections.singletonMap("messageId", message.getId())
        );
      }
    }
  }

  /**
   * Mark a single message as read
   */
  public boolean markMessageAsRead(Long messageId, Long readerId) {
    Optional<Message> messageOpt = messageRepository.findById(messageId);
    if (messageOpt.isPresent()) {
      Message message = messageOpt.get();

      // Only the receiver can mark it as read
      if (message.getReceiver().getId().equals(readerId)) {
        message.setSeen(true);
        messageRepository.save(message);

        // Notify the sender via WebSocket that their message was read
        messagingTemplate.convertAndSendToUser(
            message.getSender().getEmail(),
            "/queue/read-receipts",
            Collections.singletonMap("messageId", messageId)
        );

        return true;
      }
    }
    return false;
  }
  public List<ConversationMetadataDTO> getConversationsMetadataForUser(Long userId) {
    // Get full conversations first
    return messageRepository.getUniqueConversationsForUser(userId);

  }

  /**
   * Get conversations for a user
   */
  public List<ConversationDTO> getConversationsForUser(Long userId) {
    // Get distinct users this user has conversed with
    List<Object[]> conversationUsers = messageRepository.findDistinctConversationPartners(userId);

    Map<Long, Map<Long, ConversationDTO>> conversationsByUserAndItem = new HashMap<>();

    for (Object[] userData : conversationUsers) {
      Long otherUserId = (Long) userData[0];
      String firstName = (String) userData[1];
      String lastName = (String) userData[2];

      // Get messages between users
      List<Message> messages = messageRepository.findMessagesBetweenUsers(userId, otherUserId);

      // Group messages by itemId
      Map<Long, List<Message>> messagesByItem = messages.stream()
          .filter(m -> m.getItemId() != null)
          .collect(Collectors.groupingBy(Message::getItemId));

      // If there are messages without itemId, group them under itemId 0
      List<Message> messagesWithoutItem = messages.stream()
          .filter(m -> m.getItemId() == null)
          .collect(Collectors.toList());

      if (!messagesWithoutItem.isEmpty()) {
        messagesByItem.put(0L, messagesWithoutItem);
      }

      // Create a conversation DTO for each user-item pair
      for (Map.Entry<Long, List<Message>> entry : messagesByItem.entrySet()) {
        Long itemId = entry.getKey();
        List<Message> itemMessages = entry.getValue();

        // Get the most recent message
        Message lastMessage = itemMessages.stream()
            .max(Comparator.comparing(Message::getTimestamp))
            .orElse(null);

        if (lastMessage != null) {
          // Count unread messages
          long unreadCount = itemMessages.stream()
              .filter(m -> !m.isSeen() && m.getReceiver().getId().equals(userId))
              .count();

          // Create ConversationDTO
          ConversationDTO conversationDTO = new ConversationDTO();
          conversationDTO.setUserId(otherUserId);
          conversationDTO.setUserName(firstName + " " + lastName);
          conversationDTO.setUnreadCount((int) unreadCount);
          conversationDTO.setItemId(itemId == 0L ? null : itemId);

          // Convert messages to DTOs
          List<MessageDTO> messageDTOs = itemMessages.stream().map(message -> {
            MessageDTO dto = new MessageDTO();
            dto.setId(message.getId());
            dto.setSenderId(message.getSender().getId());
            dto.setReceiverId(message.getReceiver().getId());
            dto.setContent(message.getMessage());
            dto.setTimestamp(message.getTimestamp().toString());
            dto.setRead(message.isSeen());
            dto.setItemId(message.getItemId());

            // Is this message from the current user?
            boolean fromCurrentUser = message.getSender().getId().equals(userId);

            if (fromCurrentUser) {
              dto.setSenderName("You");
              dto.setReceiverName(firstName + " " + lastName);
            } else {
              dto.setSenderName(firstName + " " + lastName);
              dto.setReceiverName("You");
            }

            return dto;
          }).collect(Collectors.toList());

          conversationDTO.setMessages(messageDTOs);

          // Set the last message
          MessageDTO lastMessageDTO = messageDTOs.stream()
              .max(Comparator.comparing(m -> m.getTimestamp()))
              .orElse(null);

          conversationDTO.setLastMessage(lastMessageDTO);

          // Create a unique key for user-item combination
          if (conversationsByUserAndItem.containsKey(otherUserId)) {
            conversationsByUserAndItem.get(otherUserId).put(itemId, conversationDTO);
          } else {
            Map<Long, ConversationDTO> itemMap = new HashMap<>();
            itemMap.put(itemId, conversationDTO);
            conversationsByUserAndItem.put(otherUserId, itemMap);
          }
        }
      }
    }

    // Flatten the nested maps into a list
    List<ConversationDTO> result = new ArrayList<>();
    for (Map<Long, ConversationDTO> itemMap : conversationsByUserAndItem.values()) {
      result.addAll(itemMap.values());
    }

    // Sort by last message timestamp (newest first)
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
//
//  public List<ConversationMetadataDTO> getConversationsMetadataForUser(Long userId) {
//    // Get full conversations first
//    List<ConversationDTO> conversations = getConversationsForUser(userId);
//
//    // Convert to metadata objects (without full message histories)
//    return conversations.stream()
//        .map(convo -> {
//          ConversationMetadataDTO metadata = new ConversationMetadataDTO();
//          metadata.setUserId(convo.getUserId());
//          metadata.setUserName(convo.getUserName());
//          metadata.setUnreadCount(convo.getUnreadCount());
//          metadata.setItemId(convo.getItemId());
//          metadata.setLastMessage(convo.getLastMessage());
//          return metadata;
//        })
//        .collect(Collectors.toList());
//  }
}
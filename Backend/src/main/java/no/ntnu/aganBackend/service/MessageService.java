package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.repository.MessageRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Sends a message from one user to another.
     *
     * @param message the message to send
     * @return true if successful, false otherwise
     */
    public boolean sendMessage(Message message) {
        return messageRepository.addMessage(message);
    }

    /**
     * Gets messages between two users.
     *
     * @param user1Email the email of the first user
     * @param user2Email the email of the second user
     * @return the messages between the users
     */
    public List<Message> getMessagesBetween(String user1Email, String user2Email) {
        return messageRepository.getMessagesBetween(user1Email, user2Email);
    }

    /**
     * Marks messages as seen.
     *
     * @param senderEmail the email of the sender
     * @param receiverEmail the email of the receiver
     * @return true if successful, false otherwise
     */
    public boolean markMessagesAsSeen(String senderEmail, String receiverEmail) {
        return messageRepository.markMessagesAsSeen(senderEmail, receiverEmail);
    }

    /**
     * Converts a Message to MessageDTO
     */
    private MessageDTO convertToDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setSenderId(message.getSender().getId());
        dto.setReceiverId(message.getReceiver().getId());
        dto.setSenderName(message.getSender().getFirstname() + " " + message.getSender().getLastname());
        dto.setReceiverName(message.getReceiver().getFirstname() + " " + message.getReceiver().getLastname());
        dto.setContent(message.getMessage());
        dto.setTimestamp(message.getTimestamp().toString());
        dto.setRead(message.isSeen());
        dto.setItemId(message.getItemId());
        return dto;
    }

    /**
     * Gets all conversations for a user
     */
    public List<ConversationDTO> getConversationsForUser(Long userId) {
        // Get all messages where the user is sender or receiver
        List<Message> sentMessages = messageRepository.getMessagesSentByUserId(userId);
        List<Message> receivedMessages = messageRepository.getMessagesReceivedByUserId(userId);

        // Combine and remove duplicates
        Set<Message> allMessages = new HashSet<>();
        allMessages.addAll(sentMessages);
        allMessages.addAll(receivedMessages);

        // Group by other user
        Map<Long, List<Message>> conversationMap = new HashMap<>();

        for (Message message : allMessages) {
            Long otherUserId;
            if (message.getSender().getId().equals(userId)) {
                otherUserId = message.getReceiver().getId();
            } else {
                otherUserId = message.getSender().getId();
            }

            if (!conversationMap.containsKey(otherUserId)) {
                conversationMap.put(otherUserId, new ArrayList<>());
            }
            conversationMap.get(otherUserId).add(message);
        }

        // Create DTOs for each conversation
        List<ConversationDTO> result = new ArrayList<>();

        for (Map.Entry<Long, List<Message>> entry : conversationMap.entrySet()) {
            Long otherUserId = entry.getKey();
            List<Message> messages = entry.getValue();

            // Sort messages by timestamp
            messages.sort(Comparator.comparing(Message::getTimestamp));

            User otherUser = userRepository.findUserById(otherUserId);
            if (otherUser == null) continue; // Skip if user not found

            ConversationDTO dto = new ConversationDTO();
            dto.setUserId(otherUserId);
            dto.setUserName(otherUser.getFirstname() + " " + otherUser.getLastname());

            // Convert messages to DTOs
            List<MessageDTO> messageDTOs = messages.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            dto.setMessages(messageDTOs);

            // Count unread messages
            int unreadCount = (int) messages.stream()
                    .filter(m -> m.getReceiver().getId().equals(userId) && !m.isSeen())
                    .count();
            dto.setUnreadCount(unreadCount);

            // Set last message
            if (!messages.isEmpty()) {
                Message lastMessage = messages.get(messages.size() - 1);
                dto.setLastMessage(convertToDTO(lastMessage));

                // Set the itemId for the conversation from the last message
                // This assumes that all messages in a conversation are about the same item
                // If not, you may need a more complex strategy to determine the main itemId
                dto.setItemId(lastMessage.getItemId());
            }

            result.add(dto);
        }

        return result;
    }
    /**
     * Gets messages between two users as DTOs
     */
    public List<MessageDTO> getMessagesBetweenAsDTO(String currentUserEmail, String otherUserEmail) {
        List<Message> messages = getMessagesBetween(currentUserEmail, otherUserEmail);
        return messages.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mark a specific message as read by ID
     * @param messageId The ID of the message to mark as read
     * @param currentUserId The ID of the user marking the message as read
     * @return true if successful, false if message not found or user not authorized
     */
    public boolean markMessageAsRead(Long messageId, Long currentUserId) {
        Message message = messageRepository.findById(messageId).orElse(null);

        if (message == null) {
            return false;
        }

        // Ensure the current user is the recipient of the message
        if (!message.getReceiver().getId().equals(currentUserId)) {
            return false;
        }

        message.setSeen(true);
        messageRepository.save(message);
        return true;
    }
}
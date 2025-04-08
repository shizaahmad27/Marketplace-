package no.ntnu.aganBackend.controller.websocket;

import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.websocket.ChatMessage;
import no.ntnu.aganBackend.model.websocket.ReadReceipt;
import no.ntnu.aganBackend.model.websocket.TypingStatus;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.repository.message.MessageRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.service.message.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.sql.Timestamp;
import java.util.Optional;

@Controller
public class WebSocketController {

  private static final Logger logger = LoggerFactory.getLogger(WebSocketController.class);

  @Autowired
  private SimpMessagingTemplate messagingTemplate;

  @Autowired
  private MessageService messageService;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private MessageRepository messageRepository;

  /**
   * Handle chat messages sent from clients
   */
  @MessageMapping("/send")
  public void handleChatMessage(@Payload ChatMessage chatMessage, Principal principal) {
    logger.info("Received message: {}", chatMessage.getContent());

    // Find sender from principal
    User sender = userRepository.findUserByEmail(principal.getName());

    if (sender == null) {
      logger.error("Sender not found for email: {}", principal.getName());
      return;
    }

    // Find receiver
    User receiver = userRepository.findUserById(chatMessage.getReceiverId());
    if (receiver == null) {
      logger.error("Receiver not found for ID: {}", chatMessage.getReceiverId());
      return;
    }

    // Create and save the message
    Message message = new Message();
    message.setSender(sender);
    message.setReceiver(receiver);
    message.setMessage(chatMessage.getContent());
    message.setTimestamp(new Timestamp(System.currentTimeMillis()));
    message.setSeen(false);
    message.setItemId(chatMessage.getItemId());

    boolean success = messageService.sendMessage(message);

    if (success) {
      // Create DTO for WebSocket response
      MessageDTO messageDTO = new MessageDTO();
      messageDTO.setId(message.getId());
      messageDTO.setSenderId(sender.getId());
      messageDTO.setReceiverId(receiver.getId());
      messageDTO.setSenderName(sender.getFirstname() + " " + sender.getLastname());
      messageDTO.setReceiverName(receiver.getFirstname() + " " + receiver.getLastname());
      messageDTO.setContent(message.getMessage());
      messageDTO.setTimestamp(message.getTimestamp().toString());
      messageDTO.setRead(message.isSeen());
      messageDTO.setItemId(message.getItemId());

      // Log the destination we're sending to
      logger.info("Sending message to user destination: /user/{}/queue/messages", receiver.getEmail());

      // Send to the receiver
      messagingTemplate.convertAndSendToUser(
          receiver.getEmail(),
          "/queue/messages",
          messageDTO
      );

      // Also send via topic as fallback
      logger.info("Sending message to topic destination: /topic/messages");
      messagingTemplate.convertAndSend("/topic/messages", messageDTO);

      // Send back to sender for confirmation
      logger.info("Sending confirmation to sender: /user/{}/queue/messages", sender.getEmail());
      messagingTemplate.convertAndSendToUser(
          sender.getEmail(),
          "/queue/messages",
          messageDTO
      );

      logger.info("Message sent from {} to {}", sender.getEmail(), receiver.getEmail());
    } else {
      logger.error("Failed to save message from {} to {}", sender.getEmail(), receiver.getEmail());
    }
  }

  /**
   * Handle typing status
   */
  @MessageMapping("/chat.typing")
  public void handleTypingStatus(@Payload TypingStatus typingStatus, Principal principal) {
    User sender = userRepository.findUserByEmail(principal.getName());

    if (sender == null) {
      logger.error("User not found for email: {}", principal.getName());
      return;
    }

    // Verify sender ID matches authenticated user
    if (!sender.getId().equals(typingStatus.getSenderId())) {
      logger.error("User ID mismatch: {} vs {}", sender.getId(), typingStatus.getSenderId());
      return;
    }

    // Find receiver
    User receiver = userRepository.findUserById(typingStatus.getReceiverId());
    if (receiver == null) {
      logger.error("Receiver not found for ID: {}", typingStatus.getReceiverId());
      return;
    }

    // Set sender name for frontend convenience
    typingStatus.setSenderId(sender.getId());

    // Send typing status to receiver via user destination
    logger.info("Sending typing status to: /user/{}/queue/typing", receiver.getEmail());
    messagingTemplate.convertAndSendToUser(
        receiver.getEmail(),
        "/queue/typing",
        typingStatus
    );

    // Also send via topic as fallback
    logger.info("Sending typing status to topic: /topic/typing");
    messagingTemplate.convertAndSend("/topic/typing", typingStatus);
  }

  /**
   * Handle read receipts
   */
  @MessageMapping("/chat.read")
  public void handleReadReceipt(@Payload ReadReceipt readReceipt, Principal principal) {
    User reader = userRepository.findUserByEmail(principal.getName());

    if (reader == null) {
      logger.error("User not found for email: {}", principal.getName());
      return;
    }

    // Verify reader ID matches authenticated user
    if (!reader.getId().equals(readReceipt.getReaderId())) {
      logger.error("User ID mismatch for read receipt");
      return;
    }

    // Mark message as read
    Optional<Message> messageOpt = messageRepository.findById(readReceipt.getMessageId());
    if (messageOpt.isPresent()) {
      Message message = messageOpt.get();

      // Only the receiver can mark a message as read
      if (!message.getReceiver().getId().equals(reader.getId())) {
        logger.error("User {} is not the receiver of message {}", reader.getId(), message.getId());
        return;
      }

      // Update read status
      message.setSeen(true);
      messageRepository.save(message);

      // Notify the original sender via user destination
      logger.info("Sending read receipt to: /user/{}/queue/read-receipts", message.getSender().getEmail());
      messagingTemplate.convertAndSendToUser(
          message.getSender().getEmail(),
          "/queue/read-receipts",
          readReceipt
      );

      // Also send via topic as fallback
      logger.info("Sending read receipt to topic: /topic/read-receipts");
      messagingTemplate.convertAndSend("/topic/read-receipts", readReceipt);
    } else {
      logger.error("Message not found for ID: {}", readReceipt.getMessageId());
    }
  }
}
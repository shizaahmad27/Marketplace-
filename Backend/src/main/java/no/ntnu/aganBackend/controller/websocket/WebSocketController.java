package no.ntnu.aganBackend.controller.websocket;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "WebSocket", description = "WebSocket endpoints for real-time messaging")
@Controller
public class WebSocketController {

  private static final Logger LOGGER = LoggerFactory.getLogger(WebSocketController.class);

  @Autowired
  private SimpMessagingTemplate messagingTemplate;

  @Autowired
  private MessageService messageService;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private MessageRepository messageRepository;

  @Operation(summary = "Handle chat messages", description = "Processes and delivers chat messages between users")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Message processed and delivered successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid message format"),
      @ApiResponse(responseCode = "404", description = "Receiver or sender not found")
  })
  @MessageMapping("/send")
  public void handleChatMessage(@Payload ChatMessage chatMessage, Principal principal) {
    LOGGER.info("Received message: {}", chatMessage.getContent());

    User sender = userRepository.findUserByEmail(principal.getName());
    if (sender == null) {
      LOGGER.error("Sender not found for email: {}", principal.getName());
      return;
    }

    User receiver = userRepository.findUserById(chatMessage.getReceiverId());
    if (receiver == null) {
      LOGGER.error("Receiver not found for ID: {}", chatMessage.getReceiverId());
      return;
    }

    Message message = new Message();
    message.setSender(sender);
    message.setReceiver(receiver);
    message.setMessage(chatMessage.getContent());
    message.setTimestamp(new Timestamp(System.currentTimeMillis()));
    message.setSeen(false);
    message.setItemId(chatMessage.getItemId());

    boolean success = messageService.sendMessage(message);

    if (success) {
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

      LOGGER.info("Sending message to user destination: /user/{}/queue/messages", receiver.getEmail());
      messagingTemplate.convertAndSendToUser(
          receiver.getEmail(),
          "/queue/messages",
          messageDTO
      );

      LOGGER.info("Sending message to topic destination: /topic/messages");
      messagingTemplate.convertAndSend("/topic/messages", messageDTO);

      LOGGER.info("Sending confirmation to sender: /user/{}/queue/messages", sender.getEmail());
      messagingTemplate.convertAndSendToUser(
          sender.getEmail(),
          "/queue/messages",
          messageDTO
      );

      LOGGER.info("Message sent from {} to {}", sender.getEmail(), receiver.getEmail());
    } else {
      LOGGER.error("Failed to save message from {} to {}", sender.getEmail(), receiver.getEmail());
    }
  }

  @Operation(summary = "Handle typing status", description = "Processes typing status notifications between users")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Typing status processed and delivered successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid typing status format"),
      @ApiResponse(responseCode = "404", description = "Receiver or sender not found")
  })
  @MessageMapping("/chat.typing")
  public void handleTypingStatus(@Payload TypingStatus typingStatus, Principal principal) {
    User sender = userRepository.findUserByEmail(principal.getName());

    if (sender == null) {
      LOGGER.error("User not found for email: {}", principal.getName());
      return;
    }

    if (!sender.getId().equals(typingStatus.getSenderId())) {
      LOGGER.error("User ID mismatch: {} vs {}", sender.getId(), typingStatus.getSenderId());
      return;
    }

    User receiver = userRepository.findUserById(typingStatus.getReceiverId());
    if (receiver == null) {
      LOGGER.error("Receiver not found for ID: {}", typingStatus.getReceiverId());
      return;
    }

    typingStatus.setSenderId(sender.getId());

    LOGGER.info("Sending typing status to: /user/{}/queue/typing", receiver.getEmail());
    messagingTemplate.convertAndSendToUser(
        receiver.getEmail(),
        "/queue/typing",
        typingStatus
    );

    LOGGER.info("Sending typing status to topic: /topic/typing");
    messagingTemplate.convertAndSend("/topic/typing", typingStatus);
  }

  @Operation(summary = "Handle read receipts", description = "Processes read receipt notifications between users")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Read receipt processed and delivered successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid read receipt format"),
      @ApiResponse(responseCode = "404", description = "Message or user not found")
  })
  @MessageMapping("/chat.read")
  public void handleReadReceipt(@Payload ReadReceipt readReceipt, Principal principal) {
    User reader = userRepository.findUserByEmail(principal.getName());

    if (reader == null) {
      LOGGER.error("User not found for email: {}", principal.getName());
      return;
    }

    if (!reader.getId().equals(readReceipt.getReaderId())) {
      LOGGER.error("User ID mismatch for read receipt");
      return;
    }

    Optional<Message> messageOpt = messageRepository.findById(readReceipt.getMessageId());
    if (messageOpt.isPresent()) {
      Message message = messageOpt.get();

      if (!message.getReceiver().getId().equals(reader.getId())) {
        LOGGER.error("User {} is not the receiver of message {}", reader.getId(), message.getId());
        return;
      }

      message.setSeen(true);
      messageRepository.save(message);

      LOGGER.info("Sending read receipt to: /user/{}/queue/read-receipts", message.getSender().getEmail());
      messagingTemplate.convertAndSendToUser(
          message.getSender().getEmail(),
          "/queue/read-receipts",
          readReceipt
      );

      LOGGER.info("Sending read receipt to topic: /topic/read-receipts");
      messagingTemplate.convertAndSend("/topic/read-receipts", readReceipt);
    } else {
      LOGGER.error("Message not found for ID: {}", readReceipt.getMessageId());
    }
  }
}
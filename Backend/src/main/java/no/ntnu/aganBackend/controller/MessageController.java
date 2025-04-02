package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.dto.MessageRequest;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import no.ntnu.aganBackend.service.MessageService;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Message", description = "Endpoints for messaging functionality")
@RestController
@RequestMapping("/messages")
public class MessageController {

  @Autowired
  private MessageService messageService;

    @Autowired
    private UserRepository userRepository;

@Operation(summary = "Start conversation with a user", description = "Allows a user to start a conversation with another user")
@PostMapping("/startConversation")
public ResponseEntity<String> startConversation(
        @RequestBody MessageRequest request,
        @RequestParam("senderEmail") String senderEmail) {

    // Use your existing UserRepository to get users
    User sender = userRepository.findUserByEmail(senderEmail);
    User recipient = userRepository.findUserById(request.getRecipientId());

    if (sender == null || recipient == null) {
        return ResponseEntity.badRequest().body("Invalid sender or recipient");
    }

    // Create and send message
    Message message = new Message();
    message.setSender(sender);
    message.setReceiver(recipient);
    message.setMessage(request.getMessage());
    message.setTimestamp(new java.sql.Timestamp(System.currentTimeMillis()));
    message.setSeen(false);

    boolean success = messageService.sendMessage(message);

    if (success) {
        return ResponseEntity.ok("Conversation started successfully");
    } else {
        return ResponseEntity.badRequest().body("Failed to start conversation");
    }
}
  @Operation(summary = "Send a new message", description = "Allows a user to send a message")
  @PostMapping
  public ResponseEntity<String> sendMessage(@RequestBody Message message) {
    boolean success = messageService.sendMessage(message);
    if (success) {
      return ResponseEntity.ok("Message sent successfully");
    }
    return ResponseEntity.badRequest().body("Failed to send message");
  }


  @Operation(summary = "Get messages sent by a user", description = "Retrieves a list of messages sent by the given email address")
  @GetMapping("/sent")
  public ResponseEntity<List<Message>> getMessagesSentBy(@RequestParam("email") String email) {
    List<Message> messages = messageService.getMessagesSentBy(email);
    return ResponseEntity.ok(messages);
  }

  @Operation(summary = "Get messages received by a user", description = "Retrieves a list of messages received by the given email address")
  @GetMapping("/received")
  public ResponseEntity<List<Message>> getMessagesReceivedBy(@RequestParam("email") String email) {
    List<Message> messages = messageService.getMessagesReceivedBy(email);
    return ResponseEntity.ok(messages);
  }

  @Operation(summary = "Get messages between two users", description = "Retrieves a list of messages exchanged between two users, ordered by timestamp")
  @GetMapping("/conversation")
  public ResponseEntity<List<Message>> getMessagesBetween(
      @RequestParam("from") String fromEmail,
      @RequestParam("to") String toEmail,
      @RequestParam(value = "markSeen", defaultValue = "true") boolean markSeen) {

    List<Message> messages = messageService.getMessagesBetween(fromEmail, toEmail);

    // Mark messages as seen if requested
    if (markSeen) {
      messageService.markMessagesAsSeen(fromEmail, toEmail);
    }

    return ResponseEntity.ok(messages);
  }

  @Operation(summary = "Mark messages as seen", description = "Marks all messages from sender to receiver as seen")
  @PutMapping("/seen")
  public ResponseEntity<String> markMessagesAsSeen(
      @RequestParam("from") String fromEmail,
      @RequestParam("to") String toEmail) {

    boolean success = messageService.markMessagesAsSeen(fromEmail, toEmail);
    if (success) {
      return ResponseEntity.ok("Messages marked as seen");
    }
    return ResponseEntity.badRequest().body("Failed to mark messages as seen");
  }

  @Operation(summary = "Get unread message count", description = "Gets the count of unread messages for a user")
  @GetMapping("/unread/count")
  public ResponseEntity<Integer> getUnreadMessageCount(@RequestParam("email") String email) {
    int count = messageService.getUnreadMessageCount(email);
    return ResponseEntity.ok(count);
  }
}
package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.service.MessageService;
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
  public ResponseEntity<List<Message>> getMessagesBetween(@RequestParam("from") String fromEmail,
                                                          @RequestParam("to") String toEmail) {
    List<Message> messages = messageService.getMessagesBetween(fromEmail, toEmail);
    return ResponseEntity.ok(messages);
  }
}

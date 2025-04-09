package no.ntnu.aganBackend.controller.message;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageRequest;
import no.ntnu.aganBackend.persistence.dto.message.UserDTO;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.service.message.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.List;




@Tag(name = "MessageController", description = "Endpoints for messaging functionality")
@RestController
@RequestMapping("/api/messages")
public class MessageController {

@Autowired
private MessageService messageService;

@Autowired
private UserRpackage no.ntnu.aganBackend.controller.message;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageRequest;
import no.ntnu.aganBackend.persistence.dto.message.UserDTO;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.service.message.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.List;

@Tag(name = "Messages", description = "Endpoints for messaging functionality")
@RestController
@RequestMapping("/api/messages")
public class MessageController {

private static final Logger LOGGER = LoggerFactory.getLogger(MessageController.class);

@Autowired
private MessageService messageService;

@Autowired
private UserRepository userRepository;

@Operation(summary = "Get conversations for current user", description = "Returns all conversations for the authenticated user")
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Successfully retrieved conversations"),
    @ApiResponse(responseCode = "401", description = "User not authenticated"),
    @ApiResponse(responseCode = "404", description = "User not found")
})
@GetMapping("/conversations")
public ResponseEntity<List<ConversationDTO>> getUserConversations(Authentication authentication) {
    if (authentication == null) {
        LOGGER.warn("Unauthorized access attempt to conversations");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
    }

    String email = authentication.getName();
    User currentUser = userRepository.findUserByEmail(email);

    if (currentUser == null) {
        LOGGER.error("User with email {} not found", email);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    LOGGER.info("Fetching conversations for user ID: {}", currentUser.getId());
    List<ConversationDTO> conversations = messageService.getConversationsForUser(currentUser.getId());
    return ResponseEntity.ok(conversations);
}

@Operation(summary = "Get user by ID", description = "Retrieves user information by user ID")
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
    @ApiResponse(responseCode = "404", description = "User not found")
})
@GetMapping("/users/{userId}")
public ResponseEntity<UserDTO> getUserById(@PathVariable Long userId) {
    LOGGER.info("Fetching user with ID: {}", userId);
    User user = userRepository.findUserById(userId);

    if (user == null) {
        LOGGER.warn("User not found with ID: {}", userId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    UserDTO userDTO = new UserDTO();
    userDTO.setId(user.getId());
    userDTO.setFirstname(user.getFirstname());
    userDTO.setLastname(user.getLastname());
    userDTO.setEmail(user.getEmail());

    return ResponseEntity.ok(userDTO);
}

@Operation(summary = "Send a new message", description = "Sends a message from the authenticated user to another user")
@ApiResponses(value = {
    @ApiResponse(responseCode = "201", description = "Message sent successfully"),
    @ApiResponse(responseCode = "400", description = "Invalid request data"),
    @ApiResponse(responseCode = "401", description = "User not authenticated"),
    @ApiResponse(responseCode = "500", description = "Failed to send message")
})
@PostMapping("/send")
public ResponseEntity<MessageDTO> sendMessage(
        @RequestBody MessageRequest messageRequest,
        Authentication authentication) {

    if (authentication == null) {
        LOGGER.warn("Unauthorized attempt to send message");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
    }

    LOGGER.info("Processing message from authenticated user to receiver ID: {}", messageRequest.getReceiverId());

    String email = authentication.getName();
    User sender = userRepository.findUserByEmail(email);
    User receiver = userRepository.findUserById(messageRequest.getReceiverId());

    if (sender == null || receiver == null) {
        LOGGER.error("Sender or receiver not found. Sender email: {}, Receiver ID: {}",
            email, messageRequest.getReceiverId());
        return ResponseEntity.badRequest().body(null);
    }

    Message message = new Message();
    message.setSender(sender);
    message.setReceiver(receiver);
    message.setMessage(messageRequest.getMessage());
    message.setTimestamp(new Timestamp(System.currentTimeMillis()));
    message.setSeen(false);
    message.setItemId(messageRequest.getItemId());

    boolean success = messageService.sendMessage(message);

    if (success) {
        LOGGER.info("Message sent successfully from user ID: {} to user ID: {}",
            sender.getId(), receiver.getId());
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

        return ResponseEntity.status(HttpStatus.CREATED).body(messageDTO);
    } else {
        LOGGER.error("Failed to send message from user ID: {} to user ID: {}",
            sender.getId(), receiver.getId());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }
}

@Operation(summary = "Get messages between users", description = "Retrieves messages between the authenticated user and another user")
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Successfully retrieved messages"),
    @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
    @ApiResponse(responseCode = "401", description = "User not authenticated")
})
@GetMapping("/conversation")
public ResponseEntity<List<MessageDTO>> getMessagesBetween(
        @RequestParam("userId") Long otherUserId,
        Authentication authentication) {

    if (authentication == null) {
        LOGGER.warn("Unauthorized access attempt to conversation");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
    }

    String email = authentication.getName();
    User currentUser = userRepository.findUserByEmail(email);
    User otherUser = userRepository.findUserById(otherUserId);

    if (currentUser == null || otherUser == null) {
        LOGGER.error("Current user or conversation partner not found. Current user email: {}, Other user ID: {}",
            email, otherUserId);
        return ResponseEntity.badRequest().body(null);
    }

    LOGGER.info("Fetching conversation between user ID: {} and user ID: {}",
        currentUser.getId(), otherUser.getId());
    List<MessageDTO> messages = messageService.getMessagesBetweenAsDTO(
            currentUser.getEmail(), otherUser.getEmail());

    LOGGER.info("Marking messages as seen from user ID: {} to user ID: {}",
        otherUser.getId(), currentUser.getId());
    messageService.markMessagesAsSeen(otherUser.getEmail(), currentUser.getEmail());

    return ResponseEntity.ok(messages);
}

@Operation(summary = "Mark message as read", description = "Marks a specific message as read by the authenticated user")
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Message marked as read successfully"),
    @ApiResponse(responseCode = "401", description = "User not authenticated"),
    @ApiResponse(responseCode = "404", description = "User or message not found")
})
@PutMapping("/read/{messageId}")
public ResponseEntity<Void> markMessageAsRead(@PathVariable Long messageId, Authentication authentication) {
    if (authentication == null) {
        LOGGER.warn("Unauthorized attempt to mark message as read");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    String email = authentication.getName();
    User currentUser = userRepository.findUserByEmail(email);

    if (currentUser == null) {
        LOGGER.error("User not found with email: {}", email);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    LOGGER.info("Marking message ID: {} as read for user ID: {}", messageId, currentUser.getId());
    boolean success = messageService.markMessageAsRead(messageId, currentUser.getId());

    if (success) {
        return ResponseEntity.ok().build();
    } else {
        LOGGER.warn("Failed to mark message ID: {} as read - message not found or not authorized", messageId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
}epository userRepository;


@Operation(summary = "Get conversations for current user")
@GetMapping("/conversations")
public ResponseEntity<List<ConversationDTO>> getUserConversations(Authentication authentication) {
if (authentication == null) {
  return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
}

String email = authentication.getName();
User currentUser = userRepository.findUserByEmail(email);

if (currentUser == null) {
  return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
}

List<ConversationDTO> conversations = messageService.getConversationsForUser(currentUser.getId());
return ResponseEntity.ok(conversations);
}

@Operation(summary = "Get user by ID")
@GetMapping("/users/{userId}")
public ResponseEntity<UserDTO> getUserById(@PathVariable Long userId) {
User user = userRepository.findUserById(userId);

if (user == null) {
  return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
}

UserDTO userDTO = new UserDTO();
userDTO.setId(user.getId());
userDTO.setFirstname(user.getFirstname());
userDTO.setLastname(user.getLastname());
userDTO.setEmail(user.getEmail());

return ResponseEntity.ok(userDTO);
}

@Operation(summary = "Send a new message")
@PostMapping("/send")
public ResponseEntity<MessageDTO> sendMessage(
  @RequestBody MessageRequest messageRequest,
  Authentication authentication) {

if (authentication == null) {
  return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
}
System.out.println("Received message request: " + messageRequest.getReceiverId() +
    ", content: " + messageRequest.getMessage());

String email = authentication.getName();
User sender = userRepository.findUserByEmail(email);
User receiver = userRepository.findUserById(messageRequest.getReceiverId());

if (sender == null || receiver == null) {
  return ResponseEntity.badRequest().body(null);
}

Message message = new Message();
message.setSender(sender);
message.setReceiver(receiver);
message.setMessage(messageRequest.getMessage());
message.setTimestamp(new Timestamp(System.currentTimeMillis()));
message.setSeen(false);
message.setItemId(messageRequest.getItemId()); // Save the itemId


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

  return ResponseEntity.status(HttpStatus.CREATED).body(messageDTO);
} else {
  return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
}
}

@Operation(summary = "Get messages between two users")
@GetMapping("/conversation")
public ResponseEntity<List<MessageDTO>> getMessagesBetween(
  @RequestParam("userId") Long otherUserId,
  Authentication authentication) {

if (authentication == null) {
  return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
}

String email = authentication.getName();
User currentUser = userRepository.findUserByEmail(email);
User otherUser = userRepository.findUserById(otherUserId);

if (currentUser == null || otherUser == null) {
  return ResponseEntity.badRequest().body(null);
}
List<MessageDTO> messages = messageService.getMessagesBetweenAsDTO(
      currentUser.getEmail(), otherUser.getEmail());
messageService.markMessagesAsSeen(otherUser.getEmail(), currentUser.getEmail());

return ResponseEntity.ok(messages);
}

@Operation(summary = "Get unread messages count")
@PutMapping("/read/{messageId}")
public ResponseEntity<Void> markMessageAsRead(@PathVariable Long messageId, Authentication authentication) {
if (authentication == null) {
  return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
}

String email = authentication.getName();
User currentUser = userRepository.findUserByEmail(email);

if (currentUser == null) {
  return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
}

boolean success = messageService.markMessageAsRead(messageId, currentUser.getId());

if (success) {
  return ResponseEntity.ok().build();
} else {
  return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
}
}
}
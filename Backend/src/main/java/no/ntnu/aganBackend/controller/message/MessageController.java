package no.ntnu.aganBackend.controller.message;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationDTO;
import no.ntnu.aganBackend.persistence.dto.message.ConversationMetadataDTO;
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
    private UserRepository userRepository;


    @Operation(summary = "Get conversations for current user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversations retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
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
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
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
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Message sent successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/send")
    public ResponseEntity<MessageDTO> sendMessage(
            @RequestBody MessageRequest messageRequest,
            Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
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
        message.setItemId(messageRequest.getItemId());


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
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Messages retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request, missing or invalid user"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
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
    @Operation(summary = "Gets paginated messages between two users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Messages retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request, missing or invalid user"),
            @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    @GetMapping
    public ResponseEntity<Map<String, Object>> getPaginatedMessages(
        @RequestParam("userId") Long otherUserId,
        @RequestParam("itemId") Long itemId,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int limit,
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

        Map<String, Object> result = messageService.getPaginatedMessages(
            currentUser.getId(), otherUserId, itemId, page, limit);

        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Get conversation metadata without full message history")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversation metadata retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/conversations/list")
    public ResponseEntity<List<ConversationMetadataDTO>> getUserConversationsMetadata(
        Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        String email = authentication.getName();
        User currentUser = userRepository.findUserByEmail(email);

        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        List<ConversationMetadataDTO> conversationsMetadata =
            messageService.getConversationsMetadataForUser(currentUser.getId());
        return ResponseEntity.ok(conversationsMetadata);
    }



    @Operation(summary = "Get unread messages count")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Message marked as read successfully"),
            @ApiResponse(responseCode = "401", description = "User not authenticated"),
            @ApiResponse(responseCode = "404", description = "User or message not found")
    })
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
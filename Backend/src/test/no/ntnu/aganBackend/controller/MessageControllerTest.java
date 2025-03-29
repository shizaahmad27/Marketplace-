package no.ntnu.aganBackend.controller;

import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageControllerTest {

    @Mock
    private MessageService messageService;

    @InjectMocks
    private MessageController messageController;

    private Message testMessage;
    private User sender;
    private User receiver;
    private final String SENDER_EMAIL = "sender@example.com";
    private final String RECEIVER_EMAIL = "receiver@example.com";

    @BeforeEach
    void setUp() {
        sender = new User();
        sender.setEmail(SENDER_EMAIL);

        receiver = new User();
        receiver.setEmail(RECEIVER_EMAIL);

        testMessage = new Message();
        testMessage.setMessageId(1L);
        testMessage.setSender(sender);
        testMessage.setReceiver(receiver);
        testMessage.setMessage("Test message content");
        testMessage.setTimestamp(Timestamp.from(Instant.now()));
    }

    @Nested
    @DisplayName("POST /messages Tests")
    class SendMessageTests {
        @Test
        @DisplayName("Successfully sends a message")
        void sendMessageSuccess() {
            // Arrange
            when(messageService.sendMessage(testMessage)).thenReturn(true);

            // Act
            ResponseEntity<String> response = messageController.sendMessage(testMessage);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Message sent successfully", response.getBody());
            verify(messageService, times(1)).sendMessage(testMessage);
        }

        @Test
        @DisplayName("Fails to send a message")
        void sendMessageFailure() {
            // Arrange
            when(messageService.sendMessage(testMessage)).thenReturn(false);

            // Act
            ResponseEntity<String> response = messageController.sendMessage(testMessage);

            // Assert
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Failed to send message", response.getBody());
            verify(messageService, times(1)).sendMessage(testMessage);
        }

        @Test
        @DisplayName("Handles null message")
        void sendNullMessage() {
            // Arrange
            when(messageService.sendMessage(null)).thenReturn(false);

            // Act
            ResponseEntity<String> response = messageController.sendMessage(null);

            // Assert
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("Failed to send message", response.getBody());
            verify(messageService, times(1)).sendMessage(null);
        }
    }

    @Nested
    @DisplayName("GET /messages/sent Tests")
    class GetMessagesSentByTests {
        @Test
        @DisplayName("Successfully retrieves sent messages")
        void getMessagesSentBySuccess() {
            // Arrange
            List<Message> messages = Arrays.asList(testMessage);
            when(messageService.getMessagesSentBy(SENDER_EMAIL)).thenReturn(messages);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesSentBy(SENDER_EMAIL);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(messages, response.getBody());
            verify(messageService, times(1)).getMessagesSentBy(SENDER_EMAIL);
        }

        @Test
        @DisplayName("Returns empty list when no messages sent")
        void getEmptySentMessages() {
            // Arrange
            List<Message> emptyList = Collections.emptyList();
            when(messageService.getMessagesSentBy(SENDER_EMAIL)).thenReturn(emptyList);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesSentBy(SENDER_EMAIL);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(emptyList, response.getBody());
            assertTrue(response.getBody().isEmpty());
            verify(messageService, times(1)).getMessagesSentBy(SENDER_EMAIL);
        }

        @Test
        @DisplayName("Handles invalid email format")
        void getMessagesSentByInvalidEmail() {
            // Arrange
            String invalidEmail = "invalid-email";
            List<Message> emptyList = Collections.emptyList();
            when(messageService.getMessagesSentBy(invalidEmail)).thenReturn(emptyList);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesSentBy(invalidEmail);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(emptyList, response.getBody());
            verify(messageService, times(1)).getMessagesSentBy(invalidEmail);
        }
    }

    @Nested
    @DisplayName("GET /messages/received Tests")
    class GetMessagesReceivedByTests {
        @Test
        @DisplayName("Successfully retrieves received messages")
        void getMessagesReceivedBySuccess() {
            // Arrange
            List<Message> messages = Arrays.asList(testMessage);
            when(messageService.getMessagesReceivedBy(RECEIVER_EMAIL)).thenReturn(messages);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesReceivedBy(RECEIVER_EMAIL);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(messages, response.getBody());
            verify(messageService, times(1)).getMessagesReceivedBy(RECEIVER_EMAIL);
        }

        @Test
        @DisplayName("Returns empty list when no messages received")
        void getEmptyReceivedMessages() {
            // Arrange
            List<Message> emptyList = Collections.emptyList();
            when(messageService.getMessagesReceivedBy(RECEIVER_EMAIL)).thenReturn(emptyList);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesReceivedBy(RECEIVER_EMAIL);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(emptyList, response.getBody());
            assertTrue(response.getBody().isEmpty());
            verify(messageService, times(1)).getMessagesReceivedBy(RECEIVER_EMAIL);
        }

        @Test
        @DisplayName("Handles empty email")
        void getMessagesReceivedByEmptyEmail() {
            // Arrange
            String emptyEmail = "";
            List<Message> emptyList = Collections.emptyList();
            when(messageService.getMessagesReceivedBy(emptyEmail)).thenReturn(emptyList);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesReceivedBy(emptyEmail);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(emptyList, response.getBody());
            verify(messageService, times(1)).getMessagesReceivedBy(emptyEmail);
        }
    }

    @Nested
    @DisplayName("GET /messages/conversation Tests")
    class GetMessagesBetweenTests {
        @Test
        @DisplayName("Successfully retrieves conversation between users")
        void getMessagesBetweenSuccess() {
            // Arrange
            List<Message> messages = Arrays.asList(testMessage);
            when(messageService.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL)).thenReturn(messages);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(messages, response.getBody());
            verify(messageService, times(1)).getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);
        }

        @Test
        @DisplayName("Returns empty list when no conversation exists")
        void getEmptyConversation() {
            // Arrange
            List<Message> emptyList = Collections.emptyList();
            when(messageService.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL)).thenReturn(emptyList);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(emptyList, response.getBody());
            assertTrue(response.getBody().isEmpty());
            verify(messageService, times(1)).getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);
        }

        @Test
        @DisplayName("Handles conversation with same user (self-messaging)")
        void getConversationWithSelf() {
            // Arrange
            List<Message> messages = Arrays.asList(testMessage);
            when(messageService.getMessagesBetween(SENDER_EMAIL, SENDER_EMAIL)).thenReturn(messages);

            // Act
            ResponseEntity<List<Message>> response = messageController.getMessagesBetween(SENDER_EMAIL, SENDER_EMAIL);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(messages, response.getBody());
            verify(messageService, times(1)).getMessagesBetween(SENDER_EMAIL, SENDER_EMAIL);
        }
    }
}
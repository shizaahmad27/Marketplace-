package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.repository.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private MessageService messageService;

    private Message testMessage;
    private User sender;
    private User receiver;
    private final String SENDER_EMAIL = "sender@example.com";
    private final String RECEIVER_EMAIL = "receiver@example.com";
    private final Timestamp TEST_TIMESTAMP = Timestamp.from(Instant.parse("2023-01-01T12:00:00Z"));

    @BeforeEach
    void setUp() {
        sender = new User();
        sender.setId(1L);
        sender.setEmail(SENDER_EMAIL);

        receiver = new User();
        receiver.setId(2L);
        receiver.setEmail(RECEIVER_EMAIL);

        testMessage = new Message();
        testMessage.setMessageId(1L);
        testMessage.setSender(sender);
        testMessage.setReceiver(receiver);
        testMessage.setMessage("Test message content");
        testMessage.setTimestamp(TEST_TIMESTAMP);
    }

    @Nested
    @DisplayName("sendMessage Tests")
    class SendMessageTests {
        @Test
        @DisplayName("Positive: sends message successfully with provided timestamp")
        void sendsMessageWithProvidedTimestamp() {
            when(messageRepository.addMessage(testMessage)).thenReturn(true);

            boolean result = messageService.sendMessage(testMessage);

            assertTrue(result);
            assertEquals(TEST_TIMESTAMP, testMessage.getTimestamp());
            verify(messageRepository, times(1)).addMessage(testMessage);
        }

        @Test
        @DisplayName("Positive: sends message successfully and sets timestamp if null")
        void sendsMessageAndSetsTimestampIfNull() {
            testMessage.setTimestamp(null);
            when(messageRepository.addMessage(any(Message.class))).thenReturn(true);

            boolean result = messageService.sendMessage(testMessage);

            assertTrue(result);
            assertNotNull(testMessage.getTimestamp());
            verify(messageRepository, times(1)).addMessage(testMessage);
        }

        @Test
        @DisplayName("Negative: fails to send message")
        void failsToSendMessage() {
            when(messageRepository.addMessage(testMessage)).thenReturn(false);

            boolean result = messageService.sendMessage(testMessage);

            assertFalse(result);
            verify(messageRepository, times(1)).addMessage(testMessage);
        }
    }

    @Nested
    @DisplayName("getMessagesSentBy Tests")
    class GetMessagesSentByTests {
        @Test
        @DisplayName("Returns messages sent by a user")
        void returnsMessagesSentByUser() {
            List<Message> sentMessages = Arrays.asList(testMessage);
            when(messageRepository.getMessagesSentBy(SENDER_EMAIL)).thenReturn(sentMessages);

            List<Message> result = messageService.getMessagesSentBy(SENDER_EMAIL);

            assertEquals(sentMessages, result);
            assertEquals(1, result.size());
            verify(messageRepository, times(1)).getMessagesSentBy(SENDER_EMAIL);
        }

        @Test
        @DisplayName("Returns empty list when user sent no messages")
        void returnsEmptyListWhenNoMessagesSent() {
            when(messageRepository.getMessagesSentBy(SENDER_EMAIL)).thenReturn(new ArrayList<>());

            List<Message> result = messageService.getMessagesSentBy(SENDER_EMAIL);

            assertTrue(result.isEmpty());
            verify(messageRepository, times(1)).getMessagesSentBy(SENDER_EMAIL);
        }
    }

    @Nested
    @DisplayName("getMessagesReceivedBy Tests")
    class GetMessagesReceivedByTests {
        @Test
        @DisplayName("Returns messages received by a user")
        void returnsMessagesReceivedByUser() {
            List<Message> receivedMessages = Arrays.asList(testMessage);
            when(messageRepository.getMessagesReceivedBy(RECEIVER_EMAIL)).thenReturn(receivedMessages);

            List<Message> result = messageService.getMessagesReceivedBy(RECEIVER_EMAIL);

            assertEquals(receivedMessages, result);
            assertEquals(1, result.size());
            verify(messageRepository, times(1)).getMessagesReceivedBy(RECEIVER_EMAIL);
        }

        @Test
        @DisplayName("Returns empty list when user received no messages")
        void returnsEmptyListWhenNoMessagesReceived() {
            when(messageRepository.getMessagesReceivedBy(RECEIVER_EMAIL)).thenReturn(new ArrayList<>());

            List<Message> result = messageService.getMessagesReceivedBy(RECEIVER_EMAIL);

            assertTrue(result.isEmpty());
            verify(messageRepository, times(1)).getMessagesReceivedBy(RECEIVER_EMAIL);
        }
    }

    @Nested
    @DisplayName("getMessagesBetween Tests")
    class GetMessagesBetweenTests {
        @Test
        @DisplayName("Returns messages between two users")
        void returnsMessagesBetweenUsers() {
            List<Message> conversationMessages = Arrays.asList(testMessage);
            when(messageRepository.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL))
                    .thenReturn(conversationMessages);

            List<Message> result = messageService.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);

            assertEquals(conversationMessages, result);
            assertEquals(1, result.size());
            verify(messageRepository, times(1)).getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);
        }

        @Test
        @DisplayName("Returns empty list when no messages between users")
        void returnsEmptyListWhenNoMessagesBetweenUsers() {
            when(messageRepository.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL))
                    .thenReturn(new ArrayList<>());

            List<Message> result = messageService.getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);

            assertTrue(result.isEmpty());
            verify(messageRepository, times(1)).getMessagesBetween(SENDER_EMAIL, RECEIVER_EMAIL);
        }
    }
}
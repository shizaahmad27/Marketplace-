package no.ntnu.aganBackend.persistence.repository.message;

import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.MessageRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Message Repository Tests")
class MessageRepositoryTest {

  @Autowired
  private MessageRepository messageRepository;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private UserRepository userRepository;

  private User sender;
  private User receiver;
  private Message testMessage;

  @BeforeEach
  void setUp() {
    // Only set userRepository, don't try to modify the logger
    ReflectionTestUtils.setField(messageRepository, "userRepository", userRepository);

    // Clean database
    jdbcTemplate.update("DELETE FROM messages");
    jdbcTemplate.update("DELETE FROM users");

    // Create test users
    sender = new User(null, "John", "Doe", "johndoe", "password", "john@example.com", Role.USER);
    Long senderId = userRepository.saveUser(sender);
    sender.setId(senderId);

    receiver = new User(null, "Jane", "Smith", "janesmith", "password", "jane@example.com", Role.USER);
    Long receiverId = userRepository.saveUser(receiver);
    receiver.setId(receiverId);

    // Create test message
    testMessage = new Message();
    testMessage.setSender(sender);
    testMessage.setReceiver(receiver);
    testMessage.setMessage("Test message");
    testMessage.setTimestamp(new Timestamp(System.currentTimeMillis()));
  }

  @Nested
  @DisplayName("Add Message Tests")
  class AddMessageTests {

    @Test
    @DisplayName("Should successfully add a message")
    void addMessageSuccess() {
      boolean result = messageRepository.addMessage(testMessage);

      assertTrue(result);

      List<Message> messages = jdbcTemplate.query(
              "SELECT * FROM messages WHERE sender_id = ? AND receiver_id = ?",
              (rs, rowNum) -> {
                Message message = new Message();
                message.setId(rs.getLong("id"));
                message.setMessage(rs.getString("message"));
                message.setTimestamp(rs.getTimestamp("timestamp"));
                return message;
              },
              sender.getId(), receiver.getId()
      );

      assertEquals(1, messages.size());
      assertEquals("Test message", messages.get(0).getMessage());
    }

    @Test
    @DisplayName("Should handle null timestamp")
    void addMessageWithNullTimestamp() {
      testMessage.setTimestamp(null);

      boolean result = messageRepository.addMessage(testMessage);

      assertTrue(result);
    }

    @Test
    @DisplayName("Should handle invalid users")
    void addMessageWithInvalidUsers() {
      JdbcTemplate originalTemplate = (JdbcTemplate) ReflectionTestUtils.getField(messageRepository, "template");
      JdbcTemplate mockTemplate = mock(JdbcTemplate.class);

      try {
        when(mockTemplate.update(anyString(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Database constraint violation"));

        ReflectionTestUtils.setField(messageRepository, "template", mockTemplate);

        testMessage.getSender().setId(999L);

        boolean result = messageRepository.addMessage(testMessage);

        assertFalse(result);
      } finally {
        ReflectionTestUtils.setField(messageRepository, "template", originalTemplate);
      }
    }
  }

  @Nested
  @DisplayName("Get Messages Sent By Tests")
  class GetMessagesSentByTests {

    @Test
    @DisplayName("Should retrieve messages sent by a user")
    void getMessagesSentBySuccess() {
      messageRepository.addMessage(testMessage);

      Message secondMessage = new Message();
      secondMessage.setSender(sender);
      secondMessage.setReceiver(receiver);
      secondMessage.setMessage("Second test message");
      secondMessage.setTimestamp(new Timestamp(System.currentTimeMillis()));
      messageRepository.addMessage(secondMessage);

      List<Message> messages = messageRepository.getMessagesSentBy(sender.getEmail());

      assertNotNull(messages);
      assertEquals(2, messages.size());
    }

    @Test
    @DisplayName("Should return empty list for non-existent user")
    void getMessagesSentByNonExistentUser() {
      List<Message> messages = messageRepository.getMessagesSentBy("nonexistent@example.com");

      assertNotNull(messages);
      assertTrue(messages.isEmpty());
    }
  }

  @Nested
  @DisplayName("Get Messages Received By Tests")
  class GetMessagesReceivedByTests {

    @Test
    @DisplayName("Should retrieve messages received by a user")
    void getMessagesReceivedBySuccess() {
      messageRepository.addMessage(testMessage);

      List<Message> messages = messageRepository.getMessagesReceivedBy(receiver.getEmail());

      assertNotNull(messages);
      assertEquals(1, messages.size());
      assertEquals(sender.getId(), messages.getFirst().getSender().getId());
      assertEquals(receiver.getId(), messages.getFirst().getReceiver().getId());
      assertEquals("Test message", messages.getFirst().getMessage());
    }

    @Test
    @DisplayName("Should return empty list for non-existent user")
    void getMessagesReceivedByNonExistentUser() {
      List<Message> messages = messageRepository.getMessagesReceivedBy("nonexistent@example.com");

      assertNotNull(messages);
      assertTrue(messages.isEmpty());
    }
  }

  @Nested
  @DisplayName("Get Messages Between Tests")
  class GetMessagesBetweenTests {

    @Test
    @DisplayName("Should retrieve messages between two users")
    void getMessagesBetweenSuccess() {
      messageRepository.addMessage(testMessage);

      Message replyMessage = new Message();
      replyMessage.setSender(receiver);
      replyMessage.setReceiver(sender);
      replyMessage.setMessage("Reply message");
      replyMessage.setTimestamp(new Timestamp(System.currentTimeMillis()));
      messageRepository.addMessage(replyMessage);

      List<Message> messages = messageRepository.getMessagesBetween(sender.getEmail(), receiver.getEmail());

      assertNotNull(messages);
      assertEquals(2, messages.size());
    }

    @Test
    @DisplayName("Should return empty list when one user doesn't exist")
    void getMessagesBetweenWithNonExistentUser() {
      List<Message> messages = messageRepository.getMessagesBetween(sender.getEmail(), "nonexistent@example.com");

      assertNotNull(messages);
      assertTrue(messages.isEmpty());
    }
  }

  @Test
  @DisplayName("Row mapper should correctly map database result to Message object")
  void rowMapperMapsCorrectly() throws Exception {
    jdbcTemplate.update(
            "INSERT INTO messages (sender_id, receiver_id, message, timestamp) VALUES (?, ?, ?, ?)",
            sender.getId(), receiver.getId(), "Mapped message", new Timestamp(System.currentTimeMillis())
    );

    List<Message> messages = messageRepository.getMessagesBetween(sender.getEmail(), receiver.getEmail());

    assertNotNull(messages);
    assertEquals(1, messages.size());
    Message mappedMessage = messages.get(0);
    assertNotNull(mappedMessage.getId());
    assertEquals(sender.getId(), mappedMessage.getSender().getId());
    assertEquals(receiver.getId(), mappedMessage.getReceiver().getId());
    assertEquals("Mapped message", mappedMessage.getMessage());
    assertNotNull(mappedMessage.getTimestamp());
  }
}
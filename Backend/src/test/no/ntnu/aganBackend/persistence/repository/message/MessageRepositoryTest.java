package no.ntnu.aganBackend.persistence.repository.message;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationMetadataDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@ExtendWith(MockitoExtension.class)
public class MessageRepositoryTest {

  @InjectMocks
  private MessageRepository repository;

  @Mock
  private JdbcTemplate template;

  @Mock
  private UserRepository userRepository;

  private Message createValidMessage() {
    Message message = new Message();
    User sender = new User();
    sender.setId(1L);
    message.setSender(sender);
    User receiver = new User();
    receiver.setId(2L);
    message.setReceiver(receiver);
    message.setMessage("Hello World");
    message.setTimestamp(Timestamp.valueOf(LocalDateTime.now()));
    message.setSeen(false);
    message.setItemId(10L);
    return message;
  }


  @Nested
  @DisplayName("Find Distinct Conversation Partners Tests")
  class FindDistinctConversationPartnersTests {

    @Test
    @DisplayName("Should return empty list when user has no conversations")
    void testFindDistinctConversationPartners_NoConversations() {
      // Arrange
      Long userId = 1L;
      when(template.query(
          anyString(),
          any(RowMapper.class),
          eq(userId), eq(userId), eq(userId), eq(userId), eq(userId))
      ).thenReturn(Collections.emptyList());

      // Act
      List<Object[]> result = repository.findDistinctConversationPartners(userId);

      // Assert
      assertNotNull(result);
      assertTrue(result.isEmpty());
      verify(template).query(
          anyString(),
          any(RowMapper.class),
          eq(userId), eq(userId), eq(userId), eq(userId), eq(userId)
      );
    }

    @Test
    @DisplayName("Should return list of conversation partners")
    void testFindDistinctConversationPartners_Success() {
      // Arrange
      Long userId = 1L;

      // Prepare mock result data
      List<Object[]> mockData = Arrays.asList(
          new Object[] {2L, "Jane", "Doe"},
          new Object[] {3L, "John", "Smith"}
      );

      // Mock JDBC template to return our test data
      when(template.query(
          anyString(),
          any(RowMapper.class),
          eq(userId), eq(userId), eq(userId), eq(userId), eq(userId))
      ).thenAnswer(invocation -> {
        // Extract the row mapper from the arguments
        RowMapper<Object[]> rowMapper = invocation.getArgument(1);

        // Prepare mock ResultSet for each row
        List<Object[]> results = new ArrayList<>();

        // Mock first row
        ResultSet rs1 = mock(ResultSet.class);
        when(rs1.getLong("other_user_id")).thenReturn(2L);
        when(rs1.getString("firstname")).thenReturn("Jane");
        when(rs1.getString("lastname")).thenReturn("Doe");
        results.add(rowMapper.mapRow(rs1, 0));

        // Mock second row
        ResultSet rs2 = mock(ResultSet.class);
        when(rs2.getLong("other_user_id")).thenReturn(3L);
        when(rs2.getString("firstname")).thenReturn("John");
        when(rs2.getString("lastname")).thenReturn("Smith");
        results.add(rowMapper.mapRow(rs2, 1));

        return results;
      });

      // Act
      List<Object[]> result = repository.findDistinctConversationPartners(userId);

      // Assert
      assertNotNull(result);
      assertEquals(2, result.size());

      // Check first row
      Object[] partner1 = result.get(0);
      assertEquals(2L, partner1[0]);
      assertEquals("Jane", partner1[1]);
      assertEquals("Doe", partner1[2]);

      // Check second row
      Object[] partner2 = result.get(1);
      assertEquals(3L, partner2[0]);
      assertEquals("John", partner2[1]);
      assertEquals("Smith", partner2[2]);

      // Verify template was called with correct parameters
      verify(template).query(
          anyString(),
          any(RowMapper.class),
          eq(userId), eq(userId), eq(userId), eq(userId), eq(userId)
      );
    }

    @Test
    @DisplayName("Should propagate DataAccessException when database error occurs")
    void testFindDistinctConversationPartners_DatabaseError() {
      // Arrange
      Long userId = 1L;
      DataAccessException expectedException = new DataAccessException("Database error") {
      };

      when(template.query(
          anyString(),
          any(RowMapper.class),
          eq(userId), eq(userId), eq(userId), eq(userId), eq(userId))
      ).thenThrow(expectedException);

      // Act & Assert
      DataAccessException thrown = assertThrows(DataAccessException.class,
          () -> repository.findDistinctConversationPartners(userId));

      assertEquals(expectedException, thrown);

      // Verify template was called with correct parameters
      verify(template).query(
          anyString(),
          any(RowMapper.class),
          eq(userId), eq(userId), eq(userId), eq(userId), eq(userId)
      );
    }

    @Test
    @DisplayName("Should verify that the query is properly structured")
    void testFindDistinctConversationPartners_VerifyQuery() {
      // Arrange
      Long userId = 1L;
      ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);

      when(template.query(
          sqlCaptor.capture(),
          any(RowMapper.class),
          eq(userId), eq(userId), eq(userId), eq(userId), eq(userId))
      ).thenReturn(Collections.emptyList());

      // Act
      repository.findDistinctConversationPartners(userId);

      // Assert
      String capturedSql = sqlCaptor.getValue();
      assertNotNull(capturedSql);

      // Verify SQL contains expected clauses
      assertTrue(capturedSql.contains("SELECT DISTINCT"), "SQL should have SELECT DISTINCT");
      assertTrue(capturedSql.contains("CASE"), "SQL should have CASE statement");
      assertTrue(capturedSql.contains("JOIN users u"), "SQL should join users table");
      assertTrue(capturedSql.contains("WHERE m.sender_id = ? OR m.receiver_id = ?"),
          "SQL should filter by user ID");
      assertTrue(capturedSql.contains("ORDER BY"), "SQL should include ORDER BY clause");
    }
  }

  @Nested
  @DisplayName("Add Message Tests")
  class AddMessageTests {

    @Test
    @DisplayName("Should return null when message is null")
    void testAddMessage_NullMessage() {
      Long result = repository.addMessage(null);
      assertNull(result);
    }

    @Test
    @DisplayName("Should return null when message sender is missing")
    void testAddMessage_MissingSender() {
      Message message = createValidMessage();
      message.setSender(null);
      Long result = repository.addMessage(message);
      assertNull(result);
    }

    @Test
    @DisplayName("Should return null when message receiver is missing")
    void testAddMessage_MissingReceiver() {
      Message message = createValidMessage();
      message.setReceiver(null);
      Long result = repository.addMessage(message);
      assertNull(result);
    }

    @Test
    @DisplayName("Should add message successfully with itemId present")
    void testAddMessage_Success_WithItemId() throws Exception {
      Message message = createValidMessage();
      ArgumentCaptor<PreparedStatementCreator> pscCaptor =
          ArgumentCaptor.forClass(PreparedStatementCreator.class);
      doAnswer(invocation -> {
        KeyHolder keyHolder = invocation.getArgument(1);
        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("GENERATED_KEY", 100L);
        ((GeneratedKeyHolder) keyHolder).getKeyList().add(keyMap);
        return 1;
      }).when(template).update(pscCaptor.capture(), any(KeyHolder.class));

      Long generatedId = repository.addMessage(message);
      assertNotNull(generatedId);
      assertEquals(100L, generatedId);
      assertEquals(100L, message.getId());

      PreparedStatementCreator psc = pscCaptor.getValue();
      Connection connection = mock(Connection.class);
      PreparedStatement ps = mock(PreparedStatement.class);
      String expectedSql =
          "INSERT INTO messages (sender_id, receiver_id, message, timestamp, seen, item_id) VALUES (?, ?, ?, ?, ?, ?)";
      when(connection.prepareStatement(eq(expectedSql),
          eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(ps);
      psc.createPreparedStatement(connection);

      verify(connection).prepareStatement(eq(expectedSql), eq(Statement.RETURN_GENERATED_KEYS));
      verify(ps).setLong(eq(1), eq(message.getSender().getId()));
      verify(ps).setLong(eq(2), eq(message.getReceiver().getId()));
      verify(ps).setString(eq(3), eq(message.getMessage()));
      verify(ps).setTimestamp(eq(4), eq(message.getTimestamp()));
      verify(ps).setBoolean(eq(5), eq(message.isSeen()));
      verify(ps).setLong(eq(6), eq(message.getItemId()));
    }

    @Test
    @DisplayName("Should add message successfully when itemId is null")
    void testAddMessage_Success_NullItemId() throws Exception {
      Message message = createValidMessage();
      message.setItemId(null);

      ArgumentCaptor<PreparedStatementCreator> pscCaptor =
          ArgumentCaptor.forClass(PreparedStatementCreator.class);
      doAnswer(invocation -> {
        KeyHolder keyHolder = invocation.getArgument(1);
        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("GENERATED_KEY", 101L);
        ((GeneratedKeyHolder) keyHolder).getKeyList().add(keyMap);
        return 1;
      }).when(template).update(pscCaptor.capture(), any(KeyHolder.class));

      Long generatedId = repository.addMessage(message);
      assertNotNull(generatedId);
      assertEquals(101L, generatedId);
      assertEquals(101L, message.getId());

      PreparedStatementCreator psc = pscCaptor.getValue();
      Connection connection = mock(Connection.class);
      PreparedStatement ps = mock(PreparedStatement.class);
      String expectedSql =
          "INSERT INTO messages (sender_id, receiver_id, message, timestamp, seen, item_id) VALUES (?, ?, ?, ?, ?, ?)";
      when(connection.prepareStatement(eq(expectedSql),
          eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(ps);
      psc.createPreparedStatement(connection);

      verify(ps).setLong(eq(1), eq(message.getSender().getId()));
      verify(ps).setLong(eq(2), eq(message.getReceiver().getId()));
      verify(ps).setString(eq(3), eq(message.getMessage()));
      verify(ps).setTimestamp(eq(4), eq(message.getTimestamp()));
      verify(ps).setBoolean(eq(5), eq(message.isSeen()));
      verify(ps).setNull(eq(6), eq(java.sql.Types.BIGINT));
    }

    @Test
    @DisplayName("Should propagate DataAccessException when insert fails")
    void testAddMessage_DataAccessException() {
      Message message = createValidMessage();
      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenThrow(new DataAccessException("Insert error") {
          });
      DataAccessException ex =
          assertThrows(DataAccessException.class, () -> repository.addMessage(message));
      assertTrue(ex.getMessage().contains("Insert error"));
    }
  }

  @Nested
  @DisplayName("Unique Conversations Tests")
  class UniqueConversationsTests {

    @Test
    @DisplayName("Should retrieve unique conversations for a user successfully")
    void testGetUniqueConversationsForUser_Success() {
      Long userId = 10L;
      String sql = "SELECT * FROM ("
          + "    SELECT "
          +
          "        CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END AS other_user_id, "
          + "        CONCAT(u.firstname, ' ', u.lastname) AS user_name, "
          + "        m.item_id, "
          + "        i.name AS item_name, "
          + "        m.id AS message_id, "
          + "        m.message AS message_content, "
          + "        m.timestamp AS message_time, "
          + "        m.seen AS is_seen, "
          + "        m.sender_id, "
          + "        ROW_NUMBER() OVER (PARTITION BY "
          + "            CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END, "
          + "            m.item_id "
          + "            ORDER BY m.timestamp DESC"
          + "        ) AS rn "
          + "    FROM messages m "
          +
          "    JOIN users u ON (CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END) = u.id "
          + "    JOIN items i ON m.item_id = i.id "
          + "    WHERE m.sender_id = ? OR m.receiver_id = ? "
          + ") ranked "
          + "WHERE rn = 1 "
          + "ORDER BY message_time DESC";
      ConversationMetadataDTO dto = new ConversationMetadataDTO();
      dto.setUserId(20L);
      dto.setUserName("Alice Smith");
      dto.setItemId(100L);
      dto.setItemName("ItemA");
      MessageDTO messageDto = new MessageDTO();
      messageDto.setId(1000L);
      messageDto.setContent("Hello");
      Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2023, 4, 15, 12, 0));
      messageDto.setTimestamp(String.valueOf(ts));
      messageDto.setSenderId(20L);
      dto.setLastMessage(messageDto);
      dto.setConversationKey("user_20_item_100");
      List<ConversationMetadataDTO> fakeConversations = Collections.singletonList(dto);
      when(template.query(eq(sql), any(Object[].class), any(RowMapper.class))).thenReturn(
          fakeConversations);

      String unreadCountSql = "SELECT COUNT(*) FROM messages "
          + "WHERE item_id = ? AND sender_id = ? AND receiver_id = ? AND seen = false";
      when(template.queryForObject(eq(unreadCountSql), any(Object[].class), eq(Integer.class)))
          .thenReturn(3);

      List<ConversationMetadataDTO> result = repository.getUniqueConversationsForUser(userId);
      assertNotNull(result);
      assertEquals(1, result.size());
      ConversationMetadataDTO conv = result.get(0);
      assertEquals(20L, conv.getUserId());
      assertEquals("Alice Smith", conv.getUserName());
      assertEquals(100L, conv.getItemId());
      assertEquals("ItemA", conv.getItemName());
      assertNotNull(conv.getLastMessage());
      assertEquals(1000L, conv.getLastMessage().getId());
      assertEquals(3, conv.getUnreadCount());
    }

    @Test
    @DisplayName("Should propagate DataAccessException when unique conversations query fails")
    void testGetUniqueConversationsForUser_DataAccessException() {
      Long userId = 10L;
      String sql = "SELECT * FROM ("
          + "    SELECT "
          +
          "        CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END AS other_user_id, "
          + "        CONCAT(u.firstname, ' ', u.lastname) AS user_name, "
          + "        m.item_id, "
          + "        i.name AS item_name, "
          + "        m.id AS message_id, "
          + "        m.message AS message_content, "
          + "        m.timestamp AS message_time, "
          + "        m.seen AS is_seen, "
          + "        m.sender_id, "
          + "        ROW_NUMBER() OVER (PARTITION BY "
          + "            CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END, "
          + "            m.item_id "
          + "            ORDER BY m.timestamp DESC"
          + "        ) AS rn "
          + "    FROM messages m "
          +
          "    JOIN users u ON (CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END) = u.id "
          + "    JOIN items i ON m.item_id = i.id "
          + "    WHERE m.sender_id = ? OR m.receiver_id = ? "
          + ") ranked "
          + "WHERE rn = 1 "
          + "ORDER BY message_time DESC";
      when(template.query(eq(sql), any(Object[].class), any(RowMapper.class)))
          .thenThrow(new DataAccessException("Convo query error") {
          });
      DataAccessException ex = assertThrows(DataAccessException.class,
          () -> repository.getUniqueConversationsForUser(userId));
      assertTrue(ex.getMessage().contains("Convo query error"));
    }
  }

  @Nested
  @DisplayName("Count Messages Tests")
  class CountMessagesTests {

    @Test
    @DisplayName("Should count messages correctly between users for a given item")
    void testCountMessagesByUserIdsAndItemId_Success() {
      Long user1Id = 1L;
      Long user2Id = 2L;
      Long itemId = 100L;
      String sql = "SELECT COUNT(*) FROM messages " +
          "WHERE ((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) " +
          "AND item_id = ?";
      when(
          template.queryForObject(eq(sql), eq(Integer.class), eq(user1Id), eq(user2Id), eq(user2Id),
              eq(user1Id), eq(itemId)))
          .thenReturn(5);
      int count = repository.countMessagesByUserIdsAndItemId(user1Id, user2Id, itemId);
      assertEquals(5, count);
    }
  }

  @Nested
  @DisplayName("Paginated Messages Tests")
  class PaginatedMessagesTests {

    @Test
    @DisplayName("Should retrieve paginated messages successfully for given user IDs and item")
    void testFindMessagesByUserIdsAndItemIdPaginated_Success() {
      Long user1Id = 1L;
      Long user2Id = 2L;
      Long itemId = 100L;
      int offset = 0;
      int limit = 10;
      String sql = "SELECT * FROM messages " +
          "WHERE ((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) " +
          "AND item_id = ? " +
          "ORDER BY timestamp DESC " +
          "LIMIT ? OFFSET ?";
      List<Message> messages = new ArrayList<>();
      Message message = createValidMessage();
      message.setId(1100L);
      messages.add(message);
      when(template.query(eq(sql), any(RowMapper.class), eq(user1Id), eq(user2Id),
          eq(user2Id), eq(user1Id), eq(itemId), eq(limit), eq(offset)))
          .thenReturn(messages);
      List<Message> result =
          repository.findMessagesByUserIdsAndItemIdPaginated(user1Id, user2Id, itemId, offset,
              limit);
      assertEquals(1, result.size());
      assertEquals(1100L, result.get(0).getId());
    }
  }

  @Nested
  @DisplayName("Get Message By ID Tests")
  class GetMessageByIdTests {

    @Test
    @DisplayName("Should return message when found by ID")
    void testGetMessageById_Success() {
      Long messageId = 2300L;
      Message message = createValidMessage();
      message.setId(messageId);
      String sql = "SELECT * FROM messages WHERE id = ?";
      when(template.queryForObject(eq(sql), any(RowMapper.class), eq(messageId))).thenReturn(
          message);
      Message result = repository.getMessageById(messageId);
      assertNotNull(result);
      assertEquals(messageId, result.getId());
    }

    @Test
    @DisplayName("Should return null when no message is found by ID")
    void testGetMessageById_NotFound() {
      Long messageId = 2300L;
      String sql = "SELECT * FROM messages WHERE id = ?";
      when(template.queryForObject(eq(sql), any(RowMapper.class), eq(messageId)))
          .thenThrow(new EmptyResultDataAccessException(1));
      Message result = repository.getMessageById(messageId);
      assertNull(result);
    }

    @Test
    @DisplayName("Should propagate DataAccessException when getMessageById fails")
    void testGetMessageById_DataAccessException() {
      Long messageId = 2300L;
      String sql = "SELECT * FROM messages WHERE id = ?";
      when(template.queryForObject(eq(sql), any(RowMapper.class), eq(messageId)))
          .thenThrow(new DataAccessException("Get message error") {
          });
      DataAccessException ex = assertThrows(DataAccessException.class,
          () -> repository.getMessageById(messageId));
      assertTrue(ex.getMessage().contains("Get message error"));
    }
  }

  @Nested
  @DisplayName("Find By ID Tests")
  class FindByIdTests {

    @Test
    @DisplayName("Should return message wrapped in Optional when found")
    void testFindById_Success() {
      Long messageId = 2400L;
      Message message = createValidMessage();
      message.setId(messageId);
      when(template.queryForObject(anyString(), any(RowMapper.class), eq(messageId))).thenReturn(
          message);
      Optional<Message> result = repository.findById(messageId);
      assertTrue(result.isPresent());
      assertEquals(messageId, result.get().getId());
    }

    @Test
    @DisplayName("Should propagate DataAccessException when findById fails")
    void testFindById_DataAccessException() {
      Long messageId = 2400L;
      when(template.queryForObject(anyString(), any(RowMapper.class), eq(messageId)))
          .thenThrow(new DataAccessException("FindById error") {
          });
      DataAccessException ex = assertThrows(DataAccessException.class,
          () -> repository.findById(messageId));
      assertTrue(ex.getMessage().contains("FindById error"));
    }
  }

  @Nested
  @DisplayName("Save Update Tests")
  class SaveUpdateTests {

    @Test
    @DisplayName("Should propagate DataAccessException on update error")
    void testSaveUpdate_DataAccessException() {
      Message message = createValidMessage();
      message.setId(2500L);
      String sql =
          "UPDATE messages SET sender_id = ?, receiver_id = ?, message = ?, timestamp = ?, seen = ?, item_id = ? WHERE id = ?";
      when(template.update(eq(sql),
          any(), any(), any(), any(), any(), any(), any()))
          .thenThrow(new DataAccessException("Update error") {
          });
      DataAccessException ex =
          assertThrows(DataAccessException.class, () -> repository.save(message));
      assertTrue(ex.getMessage().contains("Update error"));
    }

    @Test
    @DisplayName("Should update existing message successfully")
    void testSaveUpdate_Success() {
      Message message = createValidMessage();
      message.setId(2500L);
      String sql =
          "UPDATE messages SET sender_id = ?, receiver_id = ?, message = ?, timestamp = ?, seen = ?, item_id = ? WHERE id = ?";
      when(template.update(eq(sql),
          eq(message.getSender().getId()),
          eq(message.getReceiver().getId()),
          eq(message.getMessage()),
          eq(message.getTimestamp()),
          eq(message.isSeen()),
          eq(message.getItemId()),
          eq(message.getId())
      )).thenReturn(1);
      boolean result = repository.save(message);
      assertTrue(result);
    }

    @Test
    @DisplayName("Should return false when update affects no rows")
    void testSaveUpdate_NotFound() {
      Message message = createValidMessage();
      message.setId(2500L);
      String sql =
          "UPDATE messages SET sender_id = ?, receiver_id = ?, message = ?, timestamp = ?, seen = ?, item_id = ? WHERE id = ?";
      when(template.update(eq(sql),
          any(), any(), any(), any(), any(), any(), any()))
          .thenReturn(0);
      boolean result = repository.save(message);
      assertFalse(result);
    }
  }

  @Nested
  @DisplayName("Find Messages Between Users Tests")
  class FindMessagesBetweenUsersTests {

    @Test
    @DisplayName("Should return messages between users successfully")
    void testFindMessagesBetweenUsers_Success() {
      Long user1 = 10L;
      Long user2 = 20L;
      String sql = "SELECT * FROM messages " +
          "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
          "ORDER BY timestamp ASC";
      List<Message> messages = new ArrayList<>();
      Message message = createValidMessage();
      message.setId(2600L);
      messages.add(message);
      when(
          template.query(eq(sql), any(RowMapper.class), eq(user1), eq(user2), eq(user2), eq(user1)))
          .thenReturn(messages);
      List<Message> result = repository.findMessagesBetweenUsers(user1, user2);
      assertEquals(1, result.size());
      assertEquals(2600L, result.get(0).getId());
    }

    @Test
    @DisplayName("Should propagate DataAccessException when query for messages between users fails")
    void testFindMessagesBetweenUsers_DataAccessException() {
      Long user1 = 10L;
      Long user2 = 20L;
      String sql = "SELECT * FROM messages " +
          "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
          "ORDER BY timestamp ASC";
      when(
          template.query(eq(sql), any(RowMapper.class), eq(user1), eq(user2), eq(user2), eq(user1)))
          .thenThrow(new DataAccessException("Between error") {
          });
      DataAccessException ex = assertThrows(DataAccessException.class,
          () -> repository.findMessagesBetweenUsers(user1, user2));
      assertTrue(ex.getMessage().contains("Between error"));
    }
  }

  @Nested
  @DisplayName("Find Unread Messages Tests")
  class FindUnreadMessagesTests {

    @Test
    @DisplayName("Should return unread messages from sender to receiver successfully")
    void testFindUnreadMessagesFromSenderToReceiver_Success() {
      Long senderId = 30L;
      Long receiverId = 40L;
      String sql = "SELECT * FROM messages " +
          "WHERE sender_id = ? AND receiver_id = ? AND seen = FALSE " +
          "ORDER BY timestamp ASC";
      List<Message> messages = new ArrayList<>();
      Message message = createValidMessage();
      message.setId(2700L);
      messages.add(message);
      when(template.query(eq(sql), any(RowMapper.class), eq(senderId), eq(receiverId)))
          .thenReturn(messages);
      List<Message> result =
          repository.findUnreadMessagesFromSenderToReceiver(senderId, receiverId);
      assertEquals(1, result.size());
      assertEquals(2700L, result.get(0).getId());
    }

    @Test
    @DisplayName("Should propagate DataAccessException when unread messages query fails")
    void testFindUnreadMessagesFromSenderToReceiver_DataAccessException() {
      Long senderId = 30L;
      Long receiverId = 40L;
      String sql = "SELECT * FROM messages " +
          "WHERE sender_id = ? AND receiver_id = ? AND seen = FALSE " +
          "ORDER BY timestamp ASC";
      when(template.query(eq(sql), any(RowMapper.class), eq(senderId), eq(receiverId)))
          .thenThrow(new DataAccessException("Unread error") {
          });
      DataAccessException ex = assertThrows(DataAccessException.class,
          () -> repository.findUnreadMessagesFromSenderToReceiver(senderId, receiverId));
      assertTrue(ex.getMessage().contains("Unread error"));
    }
  }
}

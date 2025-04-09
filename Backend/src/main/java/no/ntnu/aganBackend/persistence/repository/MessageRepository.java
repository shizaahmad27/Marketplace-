package no.ntnu.aganBackend.persistence.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.dto.message.ConversationMetadataDTO;
import no.ntnu.aganBackend.persistence.dto.message.MessageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class MessageRepository {

  private static final Logger logger = LoggerFactory.getLogger(MessageRepository.class);

  @Autowired
  private JdbcTemplate template;

  @Autowired
  private UserRepository userRepository;

  /**
   * Row mapper for Message objects
   */
  private final RowMapper<Message> messageRowMapper = (rs, rowNum) -> {
    Message message = new Message();
    message.setId(rs.getLong("id"));

    Long senderId = rs.getLong("sender_id");
    Long receiverId = rs.getLong("receiver_id");

    User sender = userRepository.findUserById(senderId);
    User receiver = userRepository.findUserById(receiverId);

    message.setSender(sender);
    message.setReceiver(receiver);
    message.setMessage(rs.getString("message"));
    message.setTimestamp(rs.getTimestamp("timestamp"));
    message.setSeen(rs.getBoolean("seen"));

    // Add this line to retrieve the item_id
    try {
      message.setItemId(rs.getLong("item_id"));
      if (rs.wasNull()) {
        message.setItemId(null);
      }
    } catch (Exception e) {
      // Handle older records that might not have the column
      message.setItemId(null);
    }

    return message;
  };

  /**
   * Adds a new message to the database.
   *
   * @param message The message to add
   * @return true if successful, false otherwise
   */
  public boolean addMessage(Message message) {
    try {
      KeyHolder keyHolder = new GeneratedKeyHolder();

      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(
            "INSERT INTO messages (sender_id, receiver_id, message, timestamp, seen, item_id) VALUES (?, ?, ?, ?, ?, ?)",
            Statement.RETURN_GENERATED_KEYS
        );
        ps.setLong(1, message.getSender().getId());
        ps.setLong(2, message.getReceiver().getId());
        ps.setString(3, message.getMessage());
        ps.setTimestamp(4, message.getTimestamp());
        ps.setBoolean(5, message.isSeen());

        // Set the item_id, handling null values
        if (message.getItemId() != null) {
          ps.setLong(6, message.getItemId());
        } else {
          ps.setNull(6, java.sql.Types.BIGINT);
        }

        return ps;
      }, keyHolder);

      if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
        message.setId((Long) keyHolder.getKeys().get("id"));
      } else if (keyHolder.getKey() != null) {
        message.setId(keyHolder.getKey().longValue());
      }

      return true;
    } catch (Exception e) {
      logger.error("Error adding message: {}", e.getMessage(), e);
      return false;
    }
  }

  /**
   * Gets messages between two users.
   *
   * @param user1Email the email of the first user
   * @param user2Email the email of the second user
   * @return the messages between the users
   */
  public List<Message> getMessagesBetween(String user1Email, String user2Email) {
    String sql = "SELECT m.* FROM messages m " +
        "JOIN users s ON m.sender_id = s.id " +
        "JOIN users r ON m.receiver_id = r.id " +
        "WHERE (s.email = ? AND r.email = ?) OR (s.email = ? AND r.email = ?) " +
        "ORDER BY m.timestamp ASC";

    return template.query(sql, messageRowMapper, user1Email, user2Email, user2Email, user1Email);
  }

  /**
   * Marks messages as seen.
   *
   * @param senderEmail   the email of the sender
   * @param receiverEmail the email of the receiver
   * @return true if successful, false otherwise
   */
  public boolean markMessagesAsSeen(String senderEmail, String receiverEmail) {
    String sql = "UPDATE messages m " +
        "JOIN users s ON m.sender_id = s.id " +
        "JOIN users r ON m.receiver_id = r.id " +
        "SET m.seen = TRUE " +
        "WHERE s.email = ? AND r.email = ? AND m.seen = FALSE";

    try {
      template.update(sql, senderEmail, receiverEmail);
      return true;
    } catch (Exception e) {
      logger.error("Error marking messages as seen: {}", e.getMessage(), e);
      return false;
    }
  }

  /**
   * Gets messages sent by a user with the given ID.
   *
   * @param userId the ID of the sender
   * @return the messages sent by the user
   */
  public List<Message> getMessagesSentByUserId(Long userId) {
    String sql = "SELECT * FROM messages WHERE sender_id = ? ORDER BY timestamp DESC";
    return template.query(sql, messageRowMapper, userId);
  }

  /**
   * Gets messages received by a user with the given ID.
   *
   * @param userId the ID of the receiver
   * @return the messages received by the user
   */
  public List<Message> getMessagesReceivedByUserId(Long userId) {
    String sql = "SELECT * FROM messages WHERE receiver_id = ? ORDER BY timestamp DESC";
    return template.query(sql, messageRowMapper, userId);
  }

  /**
   * Gets all messages for a user sorted by timestamp.
   *
   * @param userId the user ID
   * @return all messages sent or received by the user
   */
  public List<Message> getAllMessagesForUser(Long userId) {
    String sql = "SELECT * FROM messages " +
        "WHERE sender_id = ? OR receiver_id = ? " +
        "ORDER BY timestamp DESC";

    return template.query(sql, messageRowMapper, userId, userId);
  }

  /**
   * Gets a message by its ID.
   *
   * @param messageId the message ID
   * @return the message, or null if not found
   */
  public Message getMessageById(Long messageId) {
    try {
      String sql = "SELECT * FROM messages WHERE id = ?";
      return template.queryForObject(sql, messageRowMapper, messageId);
    } catch (Exception e) {
      logger.debug("Message not found with ID: {}", messageId);
      return null;
    }
  }

  /**
   * Finds a message by its ID and returns as Optional
   *
   * @param messageId ID of the message to find
   * @return Optional containing the message or empty if not found
   */
  public Optional<Message> findById(Long messageId) {
    try {
      Message message = getMessageById(messageId);
      return Optional.ofNullable(message);
    } catch (Exception e) {
      logger.error("Error finding message by ID {}: {}", messageId, e.getMessage(), e);
      return Optional.empty();
    }
  }

  /**
   * Updates a message in the database
   *
   * @param message the message to update
   * @return true if successful, false otherwise
   */
  public boolean save(Message message) {
    if (message == null || message.getId() == null) {
      logger.warn("Attempted to save null message or message with null ID");
      return false;
    }

    try {
      String sql =
          "UPDATE messages SET sender_id = ?, receiver_id = ?, message = ?, timestamp = ?, seen = ?, item_id = ? WHERE id = ?";

      int updated = template.update(sql,
          message.getSender().getId(),
          message.getReceiver().getId(),
          message.getMessage(),
          message.getTimestamp(),
          message.isSeen(),
          message.getItemId(), // Add the item_id
          message.getId());

      return updated > 0;
    } catch (Exception e) {
      logger.error("Error updating message with ID {}: {}", message.getId(), e.getMessage(), e);
      return false;
    }
  }

  /**
   * Deletes a message by its ID.
   *
   * @param messageId the message ID
   * @return true if successful, false otherwise
   */
  public boolean deleteMessage(Long messageId) {
    try {
      String sql = "DELETE FROM messages WHERE id = ?";
      return template.update(sql, messageId) > 0;
    } catch (Exception e) {
      logger.error("Error deleting message with ID {}: {}", messageId, e.getMessage(), e);
      return false;
    }
  }

  /**
   * Counts unread messages for a user.
   *
   * @param userId the user ID
   * @return the count of unread messages
   */
  public int countUnreadMessagesForUser(Long userId) {
    String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND seen = FALSE";
    return template.queryForObject(sql, Integer.class, userId);
  }

  /**
   * Gets the most recent message between two users.
   *
   * @param user1Id the ID of the first user
   * @param user2Id the ID of the second user
   * @return the most recent message, or null if none exists
   */
  public Message getLatestMessageBetween(Long user1Id, Long user2Id) {
    try {
      String sql = "SELECT * FROM messages " +
          "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
          "ORDER BY timestamp DESC LIMIT 1";

      return template.queryForObject(sql, messageRowMapper, user1Id, user2Id, user2Id, user1Id);
    } catch (Exception e) {
      logger.debug("No messages found between users {} and {}", user1Id, user2Id);
      return null;
    }
  }

  /**
   * Finds messages between two users.
   *
   * @param user1Id the ID of the first user
   * @param user2Id the ID of the second user
   * @return list of messages between the two users
   */
  public List<Message> findMessagesBetweenUsers(Long user1Id, Long user2Id) {
    String sql = "SELECT * FROM messages " +
        "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
        "ORDER BY timestamp DESC " +
        "LIMIT 20";

    return template.query(sql, messageRowMapper, user1Id, user2Id, user2Id, user1Id);
  }

  /**
   * Finds unread messages from a sender to a receiver.
   *
   * @param senderId   the ID of the sender
   * @param receiverId the ID of the receiver
   * @return list of unread messages
   */
  public List<Message> findUnreadMessagesFromSenderToReceiver(Long senderId, Long receiverId) {
    String sql = "SELECT * FROM messages " +
        "WHERE sender_id = ? AND receiver_id = ? AND seen = FALSE " +
        "ORDER BY timestamp ASC";

    return template.query(sql, messageRowMapper, senderId, receiverId);
  }

  /**
   * Count messages between two users for a specific item.
   *
   * @param user1Id the ID of the first user
   * @param user2Id the ID of the second user
   * @param itemId  the ID of the item
   * @return the count of messages
   */
  public int countMessagesByUserIdsAndItemId(Long user1Id, Long user2Id, Long itemId) {
    String sql = "SELECT COUNT(*) FROM messages " +
        "WHERE ((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) " +
        "AND item_id = ?";

    return template.queryForObject(sql, Integer.class, user1Id, user2Id, user2Id, user1Id, itemId);
  }

  /**
   * Finds paginated messages between two users for a specific item.
   *
   * @param user1Id the ID of the first user
   * @param user2Id the ID of the second user
   * @param itemId  the ID of the item
   * @param offset  the offset for pagination
   * @param limit   the limit for pagination
   * @return list of paginated messages
   */
  public List<Message> findMessagesByUserIdsAndItemIdPaginated(Long user1Id, Long user2Id,
                                                               Long itemId, int offset, int limit) {
    String sql = "SELECT * FROM messages " +
        "WHERE ((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) " +
        "AND item_id = ? " +
        "ORDER BY timestamp DESC " +
        "LIMIT ? OFFSET ?";

    return template.query(sql, messageRowMapper, user1Id, user2Id, user2Id, user1Id, itemId, limit,
        offset);
  }

  public List<ConversationMetadataDTO> getUniqueConversationsForUser(Long userId) {
    String sql = "SELECT * FROM (" +
        "    SELECT " +
        "        CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END AS other_user_id, " +
        "        CONCAT(u.firstname, ' ', u.lastname) AS user_name, " +
        "        m.item_id, " +
        "        i.name AS item_name, " +
        "        m.id AS message_id, " +
        "        m.message AS message_content, " +
        "        m.timestamp AS message_time, " +
        "        m.seen AS is_seen, " +
        "        m.sender_id, " +
        "        ROW_NUMBER() OVER (PARTITION BY " +
        "            CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END, " +
        "            m.item_id " +
        "            ORDER BY m.timestamp DESC" +
        "        ) AS rn " +
        "    FROM messages m " +
        "    JOIN users u ON (CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END) = u.id " +
        "    JOIN items i ON m.item_id = i.id " +
        "    WHERE m.sender_id = ? OR m.receiver_id = ? " +
        ") ranked " +
        "WHERE rn = 1 " +
        "ORDER BY message_time DESC";

    List<ConversationMetadataDTO> conversations = template.query(sql,
        new Object[] {userId, userId, userId, userId, userId},
        (rs, rowNum) -> {
          ConversationMetadataDTO metadata = new ConversationMetadataDTO();

          // Set user information
          metadata.setUserId(rs.getLong("other_user_id"));
          metadata.setUserName(rs.getString("user_name"));

          // Set item information
          metadata.setItemId(rs.getLong("item_id"));
          metadata.setItemName(rs.getString("item_name"));

          // Create and set the last message
          MessageDTO lastMessage = new MessageDTO();
          lastMessage.setId(rs.getLong("message_id"));
          lastMessage.setMessage(rs.getString("message_content"));
          lastMessage.setTimestamp(String.valueOf(rs.getTimestamp("message_time")));
          lastMessage.setSenderId(rs.getLong("sender_id"));
          lastMessage.setContent(rs.getString("message_content"));
          metadata.setLastMessage(lastMessage);

          // Generate conversation key
          metadata.setConversationKey(
              "user_" + metadata.getUserId() + "_item_" + metadata.getItemId());

          return metadata;
        });

    // Calculate unread counts for each conversation
    for (ConversationMetadataDTO conversation : conversations) {
      String unreadCountSql = "SELECT COUNT(*) FROM messages " +
          "WHERE item_id = ? AND sender_id = ? AND receiver_id = ? AND seen = false";

      Integer unreadCount = template.queryForObject(
          unreadCountSql,
          new Object[] {conversation.getItemId(), conversation.getUserId(), userId},
          Integer.class
      );

      conversation.setUnreadCount(unreadCount != null ? unreadCount : 0);
    }

    return conversations;
  }

  /**
   * Finds distinct users a specific user has conversed with.
   *
   * @param userId the ID of the user
   * @return list of user IDs, first names, and last names the user has conversed with
   */
  public List<Object[]> findDistinctConversationPartners(Long userId) {
    String sql = "SELECT DISTINCT " +
        "CASE " +
        "   WHEN m.sender_id = ? THEN m.receiver_id " +
        "   ELSE m.sender_id " +
        "END AS other_user_id, " +
        "u.firstname, u.lastname " +
        "FROM messages m " +
        "JOIN users u ON (m.sender_id = ? AND m.receiver_id = u.id) OR (m.receiver_id = ? AND m.sender_id = u.id) " +
        "WHERE m.sender_id = ? OR m.receiver_id = ? " +
        "ORDER BY u.firstname, u.lastname";

    return template.query(sql,
        (rs, rowNum) -> new Object[] {
            rs.getLong("other_user_id"),
            rs.getString("firstname"),
            rs.getString("lastname")
        },
        userId, userId, userId, userId, userId);
  }
}
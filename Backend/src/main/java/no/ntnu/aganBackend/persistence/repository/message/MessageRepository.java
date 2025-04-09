package no.ntnu.aganBackend.persistence.repository.message;

import no.ntnu.aganBackend.model.entity.message.Message;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * <3> Message Repository </3>
 * <p>
 * This class provides methods to add, retrieve, update, and delete messages,
 * as well as to mark messages as seen and count unread messages.
 * </p>
 *
 * @see Message
 * @see User
 * @see UserRepository
 * @see JdbcTemplate
 */

@Repository
public class MessageRepository {


    /**
     * JdbcTemplate for database operations
     */

    @Autowired
    private JdbcTemplate template;

    /**
     * UserRepository for user-related operations
     */

    @Autowired
    private UserRepository userRepository;

    /**
     * RowMapper for mapping database rows to Message objects
     *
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

        try {
            message.setItemId(rs.getLong("item_id"));
            if (rs.wasNull()) {
                message.setItemId(null);
            }
        } catch (Exception e) {
            message.setItemId(null);
        }

        return message;
    };

  /**
   * Adds a new message to the database.
   *
   * @param message The message to add
   * @return the ID of the created message
   * @throws DataAccessException if there's a database error
   * @throws IllegalArgumentException if the message is invalid
   */
  public Long addMessage(Message message) {
      if (nullChecks(message)) return null;
      RepositoryLogger.logMessageDetails(message);
      KeyHolder keyHolder = new GeneratedKeyHolder();

      try {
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

              if (message.getItemId() != null) {
                  ps.setLong(6, message.getItemId());
              } else {
                  ps.setNull(6, java.sql.Types.BIGINT);
              }

              return ps;
          }, keyHolder);

          Number key = keyHolder.getKey();
          Long messageId = key != null ? key.longValue() : null;

          if (messageId != null) {
              message.setId(messageId);
              RepositoryLogger.logMessageCreation(messageId);
              return messageId;
          } else {
              RepositoryLogger.logMessageCreationError("Failed to retrieve generated ID");
              return null;
          }
      } catch (DataAccessException e) {
          RepositoryLogger.logMessageCreationError(e.getMessage());
          throw e;
      }
  }

    /**
     * Check if the message is null or if the sender and receiver are null
     * @param message message to check
     * @return true if its null
     */

    private static boolean nullChecks(Message message) {
        if (message == null) {
            RepositoryLogger.logInvalidParameter("Message cannot be null");
            return true;
        }

        if (message.getSender() == null || message.getSender().getId() == null) {
            RepositoryLogger.logInvalidParameter("Message sender cannot be null");
            return true;
        }

        if (message.getReceiver() == null || message.getReceiver().getId() == null) {
            RepositoryLogger.logInvalidParameter("Message receiver cannot be null");
            return true;
        }
        return false;
    }

    /**
     * Gets a message by its ID.
     *
     * @param messageId the message ID
     * @return the message, or null if not found
     * @throws DataAccessException if there's a database error
     */
    public Message getMessageById(Long messageId) {
        try {
            String sql = "SELECT * FROM messages WHERE id = ?";
            return template.queryForObject(sql, messageRowMapper, messageId);
        } catch (EmptyResultDataAccessException e) {
            RepositoryLogger.logMessageNotFound(messageId);
            return null;
        } catch (DataAccessException e) {
            RepositoryLogger.logMessageRetrievalError(messageId, e.getMessage());
            throw e;
        }
    }

   /**
     * Finds a message by its ID and returns as Optional
     *
     * @param messageId ID of the message to find
     * @return Optional containing the message or empty if not found
     * @throws DataAccessException if there's a database error
     */
    public Optional<Message> findById(Long messageId) {
        try {
            Message message = getMessageById(messageId);
            return Optional.ofNullable(message);
        } catch (DataAccessException e) {
            RepositoryLogger.logFindMessageByIdError(messageId, e.getMessage());
            throw e;
        }
    }

    /**
     * Updates a message in the database
     *
     * @param message the message to update
     * @return true if successful, false otherwise
     */
    public boolean save(Message message) {
        if (nullChecks(message)) return false;

        try {
            String sql = "UPDATE messages SET sender_id = ?, receiver_id = ?, message = ?, timestamp = ?, seen = ?, item_id = ? WHERE id = ?";

            int updated = template.update(sql,
                    message.getSender().getId(),
                    message.getReceiver().getId(),
                    message.getMessage(),
                    message.getTimestamp(),
                    message.isSeen(),
                    message.getItemId(),
                    message.getId());

            if (updated > 0) {
                RepositoryLogger.logMessageUpdateSuccess(message.getId());
                return true;
            } else {
                RepositoryLogger.logMessageNotFound(message.getId());
                return false;
            }
        } catch (DataAccessException e) {
            RepositoryLogger.logMessageUpdateError(message.getId(), e.getMessage());
            throw e;
        }
    }

/**
     * Finds messages between two users.
     *
     * @param user1Id the ID of the first user
     * @param user2Id the ID of the second user
     * @return list of messages between the two users
     * @throws IllegalArgumentException if user IDs are null
     * @throws DataAccessException if there's a database error
     */
    public List<Message> findMessagesBetweenUsers(Long user1Id, Long user2Id) {
        try {
            String sql = "SELECT * FROM messages " +
                    "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
                    "ORDER BY timestamp ASC";

            return template.query(sql, messageRowMapper, user1Id, user2Id, user2Id, user1Id);
        } catch (DataAccessException e) {
            RepositoryLogger.logFindMessagesBetweenUsersError(user1Id, user2Id, e.getMessage());
            throw e;
        }
    }

    /**
     * Finds unread messages from a sender to a receiver.
     *
     * @param senderId the ID of the sender
     * @param receiverId the ID of the receiver
     * @return list of unread messages
     * @throws IllegalArgumentException if sender or receiver ID is null
     * @throws DataAccessException if there's a database error
     */
    public List<Message> findUnreadMessagesFromSenderToReceiver(Long senderId, Long receiverId) {
        try {
            String sql = "SELECT * FROM messages " +
                    "WHERE sender_id = ? AND receiver_id = ? AND seen = FALSE " +
                    "ORDER BY timestamp ASC";

            return template.query(sql, messageRowMapper, senderId, receiverId);
        } catch (DataAccessException e) {
            RepositoryLogger.logFindUnreadMessagesError(senderId, receiverId, e.getMessage());
            throw e;
        }
    }

  /**
     * Finds distinct users a specific user has conversed with.
     *
     * @param userId the ID of the user
     * @return list of user IDs, first names, and last names the user has conversed with
     * @throws IllegalArgumentException if userId is null
     * @throws DataAccessException if there's a database error
     */
    public List<Object[]> findDistinctConversationPartners(Long userId) {
        try {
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
        } catch (DataAccessException e) {
            RepositoryLogger.logFindConversationPartnersError(userId, e.getMessage());
            throw e;
        }
    }
}
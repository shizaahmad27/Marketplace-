package no.ntnu.aganBackend.persistence.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * The type Message repository.
 */
@Repository
public class MessageRepository {
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
  private UserRepository userRepository = new UserRepository();

  @Autowired
  private JdbcTemplate template;

  private final RowMapper<Message> messageRowMapper = new RowMapper<Message>() {
    @Override
    public Message mapRow(ResultSet rs, int rowNum) throws SQLException {
      Message message = new Message();
      message.setId(rs.getLong("id"));
      message.setSender(userRepository.findUserById(rs.getLong("sender_id")));
      message.setReceiver(userRepository.findUserById(rs.getLong("receiver_id")));
      message.setMessage((rs.getString("message")));
      message.setTimestamp(rs.getTimestamp("timestamp"));
      // Map the seen status if the column exists
      try {
        message.setSeen(rs.getBoolean("seen"));
      } catch (SQLException e) {
        // Column might not exist yet in older database versions
        message.setSeen(false);
      }
      return message;
    }
  };

  /**
   * Add message boolean.
   *
   * @param message the message
   * @return the boolean
   */
  public Boolean addMessage(Message message) {
    String sql = "INSERT INTO messages (sender_id, receiver_id, message, timestamp, seen) VALUES (?, ?, ?, ?, ?)";
    Timestamp timestamp = message.getTimestamp() != null ? new Timestamp(message.getTimestamp().getTime()) : null;
    boolean seen = message.isSeen();

    try {
      template.update(sql, message.getSender().getId(), message.getReceiver().getId(),
                     message.getMessage(), timestamp, seen);
      logger.info("Message from {} to {} is added!", message.getSender().getId(), message.getReceiver().getId());
      return true;
    } catch (Exception e) {
      logger.error("Could not add message from {} to {}! Error: {}",
                  message.getSender().getId(), message.getReceiver().getId(), e.getMessage());
      return false;
    }
  }

  /**
   * Gets messages sent by a user with the given email.
   *
   * @param fromEmail the email of the sender
   * @return the messages sent by the user
   */
  public List<Message> getMessagesSentBy(String fromEmail) {
    User user = userRepository.findUserByEmail(fromEmail);
    if (user == null) {
      logger.error("User with email {} not found", fromEmail);
      return new ArrayList<>(); // Return empty list if user not found
    }

    String sql = "SELECT * FROM messages WHERE sender_id = ? ORDER BY timestamp DESC";
    return template.query(sql, messageRowMapper, user.getId());
  }

  /**
   * Gets messages received by.
   *
   * @param toEmail the to email
   * @return the messages received by
   */
  public List<Message> getMessagesReceivedBy(String toEmail) {
    User user = userRepository.findUserByEmail(toEmail);
    if (user == null) {
      logger.error("User with email {} not found", toEmail);
      return new ArrayList<>(); // Return empty list if user not found
    }

    String sql = "SELECT * FROM messages WHERE receiver_id = ? ORDER BY timestamp DESC";
    return template.query(sql, messageRowMapper, user.getId());
  }

  /**
   * Gets messages between.
   *
   * @param fromEmail the from email
   * @param toEmail   the to email
   * @return the messages between
   */
  public List<Message> getMessagesBetween(String fromEmail, String toEmail) {
    User fromUser = userRepository.findUserByEmail(fromEmail);
    User toUser = userRepository.findUserByEmail(toEmail);

    if (fromUser == null || toUser == null) {
      logger.error("One or both users not found: from={}, to={}", fromEmail, toEmail);
      return new ArrayList<>(); // Return empty list if either user not found
    }

    String sql = "SELECT * FROM messages WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) ORDER BY timestamp ASC";
    return template.query(sql, messageRowMapper, fromUser.getId(), toUser.getId(), toUser.getId(), fromUser.getId());
  }

  /**
   * Marks messages from one user to another as seen
   *
   * @param fromEmail sender's email
   * @param toEmail receiver's email
   */
  public void markMessagesAsSeen(String fromEmail, String toEmail) {
    User fromUser = userRepository.findUserByEmail(fromEmail);
    User toUser = userRepository.findUserByEmail(toEmail);

    if (fromUser == null || toUser == null) {
      logger.error("Cannot mark messages as seen. One or both users not found: from={}, to={}", fromEmail, toEmail);
      return;
    }

    // Mark messages from sender to receiver as seen (received by the current user)
    String sql = "UPDATE messages SET seen = TRUE WHERE sender_id = ? AND receiver_id = ? AND seen = FALSE";
    int updatedRows = template.update(sql, fromUser.getId(), toUser.getId());
    logger.info("Marked {} messages from {} to {} as seen", updatedRows, fromEmail, toEmail);
  }

  /**
   * Counts the number of unseen messages for a user
   *
   * @param email user's email
   * @return count of unseen messages
   */
  public int countUnseenMessagesForUser(String email) {
    User user = userRepository.findUserByEmail(email);
    if (user == null) {
      logger.error("Cannot count unseen messages. User not found: {}", email);
      return 0;
    }

    String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND seen = FALSE";
    return template.queryForObject(sql, Integer.class, user.getId());
  }
}
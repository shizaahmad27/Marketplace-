package no.ntnu.aganBackend.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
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
      message.setMessageId(rs.getLong("id"));
      message.setSender(userRepository.findUserById(rs.getLong("sender_id")));
      message.setReceiver(userRepository.findUserById(rs.getLong("receiver_id")));
      message.setMessage((rs.getString("message")));
      message.setTimestamp(rs.getTimestamp("timestamp"));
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
    String sql = "INSERT INTO messages (sender_id, receiver_id, message, timestamp) VALUES (?, ?, ?, ?)";
    Timestamp timestamp = message.getTimestamp() != null ? new Timestamp(message.getTimestamp().getTime()) : null;

    try {
      template.update(sql, message.getSender().getId(), message.getReceiver().getId(), message.getMessage(), timestamp);
      logger.info("Message from {} to {} is added!", message.getSender().getId(), message.getReceiver().getId());
      return true;
    } catch (Exception e) {
      logger.error("Could not add message from {} to {}!", message.getSender().getId(), message.getReceiver().getId());
      return false;
    }
  }

  /**
   * Gets messages sent by.
   *
   * @param fromEmail the from email
   * @return the messages sent by
   */
  public List<Message> getMessagesSentBy(String fromEmail) {
    String sql = "SELECT * FROM messages WHERE receiver_id = ?";
    return template.query(sql, messageRowMapper, userRepository.findUserByEmail(fromEmail).getId());
  }

  /**
   * Gets messages received by.
   *
   * @param toEmail the to email
   * @return the messages received by
   */
  public List<Message> getMessagesReceivedBy(String toEmail) {
    String sql = "SELECT * FROM messages WHERE sender_id = ?";
    return template.query(sql, messageRowMapper, userRepository.findUserByEmail(toEmail).getId());
  }

  /**
   * Gets messages between.
   *
   * @param fromEmail the from email
   * @param toEmail   the to email
   * @return the messages between
   */
  public List<Message> getMessagesBetween(String fromEmail, String toEmail) {
    String sql = "SELECT * FROM messages WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)";
    User fromUser = userRepository.findUserByEmail(fromEmail);
    User toUser = userRepository.findUserByEmail(toEmail);
    return template.query(sql, messageRowMapper, fromUser.getId(), toUser.getId(), toUser.getId(), fromUser.getId());
  }

}

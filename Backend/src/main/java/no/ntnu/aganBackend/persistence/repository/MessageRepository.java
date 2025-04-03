package no.ntnu.aganBackend.persistence.repository;

import no.ntnu.aganBackend.model.Message;
import no.ntnu.aganBackend.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class MessageRepository {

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
                        "INSERT INTO messages (sender_id, receiver_id, message, timestamp, seen) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                ps.setLong(1, message.getSender().getId());
                ps.setLong(2, message.getReceiver().getId());
                ps.setString(3, message.getMessage());
                ps.setTimestamp(4, message.getTimestamp());
                ps.setBoolean(5, message.isSeen());
                return ps;
            }, keyHolder);

            if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
                message.setId((Long) keyHolder.getKeys().get("id"));
            } else if (keyHolder.getKey() != null) {
                message.setId(keyHolder.getKey().longValue());
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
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
     * @param senderEmail the email of the sender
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
            e.printStackTrace();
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
            return null;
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
            e.printStackTrace();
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
            return null;
        }
    }
}
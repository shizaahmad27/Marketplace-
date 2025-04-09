package no.ntnu.aganBackend.persistence.repository.content;


import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import lombok.extern.slf4j.Slf4j;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.springframework.dao.DataAccessException;

/**
 * <h3>Notification Repository</h3>
 *
 * <p>This {@code NotificationRepository} class is responsible for managing notification data in the
 * database. It provides methods to create, read, update, and delete notification records.</p>
 *
 * @see Notification
 * @see JdbcTemplate
 * @see RowMapper
 */

@Slf4j
@Repository()
public class NotificationRepository {

  /**
   * JDBC Template used for database interactions.
   */

  @Autowired
  private JdbcTemplate jdbcTemplate;

/**
   * <p >Maps database result set rows to Notification objects.
   * This mapper extracts notification data from SQL query results and creates
   * corresponding Notification entities with associated User references.</p>
   *
   */

  private final RowMapper<Notification> notificationRowMapper = (rs, rowNum) -> {
      Notification notification = new Notification();
      notification.setId(rs.getLong("id"));
      notification.setType(rs.getString("type"));
      notification.setTime(rs.getTimestamp("time").toLocalDateTime());
      notification.setClickable(rs.getBoolean("clickable"));
      notification.setUnread(rs.getBoolean("unread"));
      notification.setData(rs.getString("data"));

      User user = new User();
      user.setId(rs.getLong("user_id"));
      notification.setUser(user);

      return notification;
  };

 /**
   * Retrieves notifications for a specific user, ordered by time (newest first).
   *
   * @param userId the ID of the user whose notifications to retrieve
   * @return a list of notifications for the user
   * @throws IllegalArgumentException if the provided user ID is null
   * @throws DataAccessException if a database error occurs
   */
  public List<Notification> findByUserIdOrderByTimeDesc(Long userId) {
      if (userId == null) {
          RepositoryLogger.logInvalidParameter("user ID cannot be null");
          throw new IllegalArgumentException("User ID cannot be null");
      }

      try {
          List<Notification> notifications = jdbcTemplate.query(
              "SELECT * FROM notification WHERE user_id = ? ORDER BY time DESC",
              notificationRowMapper,
              userId
          );
          RepositoryLogger.logOperation("retrieve notifications",
              String.format("found %d notifications for user %d", notifications.size(), userId));
          return notifications;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("retrieve notifications", userId, e.getMessage());
          throw e;
      }
  }

  /**
   * Finds a notification by its ID.
   *
   * @param id the ID of the notification to find
   * @return an Optional containing the notification if found, or empty if not found
   * @throws IllegalArgumentException if the provided ID is null
   * @throws DataAccessException if a database error occurs
   */
  public Optional<Notification> findById(Long id) {
    if (id == null) {
      RepositoryLogger.logInvalidParameter("notification ID cannot be null");
      throw new IllegalArgumentException("Notification ID cannot be null");
    }

    try {
      List<Notification> results = jdbcTemplate.query(
              "SELECT * FROM notification WHERE id = ?",
              notificationRowMapper,
              id
      );
      if (results.isEmpty()) {
        RepositoryLogger.logEntityNotFound("notification", id);
      } else {
        RepositoryLogger.logOperation("find notification", "found notification with ID " + id);
      }
      return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    } catch (DataAccessException e) {
      RepositoryLogger.logOperationError("find notification", id, e.getMessage());
      throw e;
    }
  }
  /**
   * Saves a notification to the database. If the notification has no ID, it will be inserted.
   * Otherwise, it will be updated.
   *
   * @param notification the notification to save
   * @return the saved notification with ID populated if it was an insert
   * @throws IllegalArgumentException if the notification or its required fields are null
   * @throws DataAccessException if a database error occurs
   */
  public Notification save(Notification notification) {
    checkNull(notification);

    try {
      if (notification.getId() == null) {
        return insert(notification);
      } else {
        return update(notification);
      }
    } catch (DataAccessException e) {
      RepositoryLogger.logOperationError("save notification",
              notification.getId(), e.getMessage());
      throw e;
    }
  }

  private static void checkNull(Notification notification) {
    if (notification == null) {
      RepositoryLogger.logInvalidParameter("notification cannot be null");
      throw new IllegalArgumentException("Notification cannot be null");
    }
    if (notification.getUser() == null || notification.getUser().getId() == null) {
      RepositoryLogger.logInvalidParameter("notification user ID cannot be null");
      throw new IllegalArgumentException("Notification user ID cannot be null");
    }
    if (notification.getType() == null) {
      RepositoryLogger.logInvalidParameter("notification type cannot be null");
      throw new IllegalArgumentException("Notification type cannot be null");
    }
  }

  /**
   * Inserts a new notification into the database.
   *
   * @param notification the notification to insert
   * @return the notification with its generated ID
   * @throws DataAccessException if a database error occurs
   */
  private Notification insert(Notification notification) {
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(
              "INSERT INTO notification (type, time, clickable, unread, data, user_id) VALUES (?, ?, ?, ?, ?, ?)",
              Statement.RETURN_GENERATED_KEYS
      );
      ps.setString(1, notification.getType());
      ps.setTimestamp(2, Timestamp.valueOf(notification.getTime()));
      ps.setBoolean(3, notification.isClickable());
      ps.setBoolean(4, notification.isUnread());
      ps.setString(5, notification.getData());
      ps.setLong(6, notification.getUser().getId());
      return ps;
    }, keyHolder);

    notification.setId(Objects.requireNonNull(keyHolder.getKey()).longValue());
    RepositoryLogger.logOperation("insert notification",
            "created notification with ID " + notification.getId());
    return notification;
  }

  /**
   * Updates an existing notification in the database.
   *
   * @param notification the notification to update
   * @return the updated notification
   * @throws DataAccessException if a database error occurs
   */
  private Notification update(Notification notification) {
    int rowsAffected = jdbcTemplate.update(
            "UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?",
            notification.getType(),
            Timestamp.valueOf(notification.getTime()),
            notification.isClickable(),
            notification.isUnread(),
            notification.getData(),
            notification.getUser().getId(),
            notification.getId()
    );

    if (rowsAffected > 0) {
      RepositoryLogger.logOperation("update notification",
              "updated notification with ID " + notification.getId());
    } else {
      RepositoryLogger.logEntityNotFound("notification", notification.getId());
    }

    return notification;
  }
}
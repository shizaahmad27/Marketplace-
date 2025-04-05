package no.ntnu.aganBackend.persistence.repository;

import no.ntnu.aganBackend.model.Notification;
import no.ntnu.aganBackend.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class NotificationRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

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

    public List<Notification> findByUserIdOrderByTimeDesc(Long userId) {
        return jdbcTemplate.query(
            "SELECT * FROM notification WHERE user_id = ? ORDER BY time DESC",
            notificationRowMapper,
            userId
        );
    }

    public Optional<Notification> findById(Long id) {
        List<Notification> results = jdbcTemplate.query(
            "SELECT * FROM notification WHERE id = ?",
            notificationRowMapper,
            id
        );
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Notification save(Notification notification) {
        if (notification.getId() == null) {
            return insert(notification);
        } else {
            return update(notification);
        }
    }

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
        return notification;
    }

    private Notification update(Notification notification) {
        jdbcTemplate.update(
            "UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?",
            notification.getType(),
            Timestamp.valueOf(notification.getTime()),
            notification.isClickable(),
            notification.isUnread(),
            notification.getData(),
            notification.getUser().getId(),
            notification.getId()
        );
        return notification;
    }
}
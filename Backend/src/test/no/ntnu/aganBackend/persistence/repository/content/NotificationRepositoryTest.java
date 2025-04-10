package no.ntnu.aganBackend.persistence.repository.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;

@ExtendWith(MockitoExtension.class)
public class NotificationRepositoryTest {

  @InjectMocks
  private NotificationRepository repository;

  @Mock
  private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

  @Nested
  @DisplayName("findByUserIdOrderByTimeDesc Tests")
  class FindByUserIdOrderByTimeDescTests {

    @Test
    @DisplayName("Should throw IllegalArgumentException when User ID is null")
    public void testFindByUserIdOrderByTimeDesc_NullUserId() {
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
              repository.findByUserIdOrderByTimeDesc(null)
      );
      assertEquals("User ID cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should return notifications ordered by time DESC when valid User ID is provided")
    public void testFindByUserIdOrderByTimeDesc_Success() {
      Long userId = 10L;
      String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY time DESC";

      Notification notification = new Notification();
      notification.setId(100L);
      notification.setType("INFO");
      LocalDateTime now = LocalDateTime.now();
      notification.setTime(now);
      notification.setClickable(true);
      notification.setUnread(true);
      notification.setData("Test data");
      User user = new User();
      user.setId(userId);
      notification.setUser(user);

      List<Notification> notifications = new ArrayList<>();
      notifications.add(notification);

      when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(userId)))
              .thenReturn(notifications);

      List<Notification> result = repository.findByUserIdOrderByTimeDesc(userId);
      assertNotNull(result);
      assertEquals(1, result.size());
      assertEquals(100L, result.get(0).getId());
    }

    @Test
    @DisplayName("Should propagate DataAccessException when the query fails")
    public void testFindByUserIdOrderByTimeDesc_DataAccessException() {
      Long userId = 10L;
      String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY time DESC";
      when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(userId)))
              .thenThrow(new DataAccessException("Query failed") {});

      DataAccessException ex = assertThrows(DataAccessException.class, () ->
              repository.findByUserIdOrderByTimeDesc(userId));
      assertTrue(ex.getMessage().contains("Query failed"));
    }
  }

  @Nested
  @DisplayName("findById Tests")
  class FindByIdTests {

    @Test
    @DisplayName("Should throw IllegalArgumentException when Notification ID is null")
    public void testFindById_NullId() {
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
              repository.findById(null)
      );
      assertEquals("Notification ID cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should return empty Optional when notification is not found")
    public void testFindById_NotFound() {
      Long id = 20L;
      String sql = "SELECT * FROM notification WHERE id = ?";
      List<Notification> emptyList = new LinkedList<>();
      when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(id))).thenReturn(emptyList);

      Optional<Notification> result = repository.findById(id);
      assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Should return Notification in Optional when found")
    public void testFindById_Found() {
      Long id = 20L;
      String sql = "SELECT * FROM notification WHERE id = ?";
      Notification notification = new Notification();
      notification.setId(id);
      notification.setType("ALERT");
      LocalDateTime time = LocalDateTime.of(2023, 4, 15, 12, 0);
      notification.setTime(time);
      notification.setClickable(false);
      notification.setUnread(true);
      notification.setData("Some alert");
      User user = new User();
      user.setId(50L);
      notification.setUser(user);

      LinkedList<Notification> list = new LinkedList<>();
      list.add(notification);
      when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(id))).thenReturn(list);

      Optional<Notification> result = repository.findById(id);
      assertTrue(result.isPresent());
      assertEquals("ALERT", result.get().getType());
    }

    @Test
    @DisplayName("Should propagate DataAccessException when query fails in findById")
    public void testFindById_DataAccessException() {
      Long id = 20L;
      String sql = "SELECT * FROM notification WHERE id = ?";
      when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(id)))
              .thenThrow(new DataAccessException("DB error") {});

      DataAccessException ex = assertThrows(DataAccessException.class, () ->
              repository.findById(id));
      assertTrue(ex.getMessage().contains("DB error"));
    }
  }

  @Nested
  @DisplayName("Save Tests")
  class SaveTests {

    @Test
    @DisplayName("Should throw IllegalArgumentException when saving a null Notification")
    public void testSave_NullNotification() {
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
              repository.save(null)
      );
      assertEquals("Notification cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when Notification user is null")
    public void testSave_NullNotificationUser() {
      Notification notification = new Notification();
      notification.setType("INFO");
      notification.setTime(LocalDateTime.now());
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
              repository.save(notification)
      );
      assertEquals("Notification user ID cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when Notification type is null")
    public void testSave_NullNotificationType() {
      Notification notification = new Notification();
      User user = new User();
      user.setId(10L);
      notification.setUser(user);
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
              repository.save(notification)
      );
      assertEquals("Notification type cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should insert new Notification successfully and return the saved Notification with generated ID")
    public void testSave_InsertNewNotification_Success() throws Exception {
      Notification notification = new Notification();
      notification.setType("INFO");
      LocalDateTime time = LocalDateTime.of(2023, 4, 15, 9, 0);
      notification.setTime(time);
      notification.setClickable(true);
      notification.setUnread(true);
      notification.setData("Data");
      User user = new User();
      user.setId(99L);
      notification.setUser(user);

      ArgumentCaptor<PreparedStatementCreator> pscCaptor =
              ArgumentCaptor.forClass(PreparedStatementCreator.class);

      doAnswer(invocation -> {
        KeyHolder keyHolder = invocation.getArgument(1);
        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("GENERATED_KEY", 555L);
        ((GeneratedKeyHolder) keyHolder).getKeyList().add(keyMap);
        return 1;
      }).when(jdbcTemplate).update(pscCaptor.capture(), any(KeyHolder.class));

      Notification saved = repository.save(notification);
      assertNotNull(saved.getId());
      assertEquals(555L, saved.getId());

      PreparedStatementCreator psc = pscCaptor.getValue();
      Connection connection = mock(Connection.class);
      PreparedStatement ps = mock(PreparedStatement.class);
      String expectedSql = "INSERT INTO notification (type, time, clickable, unread, data, user_id) VALUES (?, ?, ?, ?, ?, ?)";
      when(connection.prepareStatement(eq(expectedSql), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(ps);

      psc.createPreparedStatement(connection);

      verify(connection).prepareStatement(eq(expectedSql), eq(Statement.RETURN_GENERATED_KEYS));
      verify(ps).setString(eq(1), eq(notification.getType()));
      verify(ps).setTimestamp(eq(2), eq(Timestamp.valueOf(notification.getTime())));
      verify(ps).setBoolean(eq(3), eq(notification.isClickable()));
      verify(ps).setBoolean(eq(4), eq(notification.isUnread()));
      verify(ps).setString(eq(5), eq(notification.getData()));
      verify(ps).setLong(eq(6), eq(notification.getUser().getId()));
    }

    @Test
    @DisplayName("Should update an existing Notification successfully")
    public void testSave_UpdateExistingNotification_Success() {
      Notification notification = new Notification();
      notification.setId(777L);
      notification.setType("ALERT");
      LocalDateTime time = LocalDateTime.of(2023, 4, 15, 10, 30);
      notification.setTime(time);
      notification.setClickable(false);
      notification.setUnread(false);
      notification.setData("Old Data");
      User user = new User();
      user.setId(88L);
      notification.setUser(user);

      String updateSql = "UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?";
      when(jdbcTemplate.update(eq(updateSql),
              eq(notification.getType()),
              eq(Timestamp.valueOf(notification.getTime())),
              eq(notification.isClickable()),
              eq(notification.isUnread()),
              eq(notification.getData()),
              eq(notification.getUser().getId()),
              eq(notification.getId())
      )).thenReturn(1);

      Notification updated = repository.save(notification);
      assertEquals(777L, updated.getId());
    }

    @Test
    @DisplayName("Should return the Notification when update returns 0 rows")
    public void testSave_UpdateExistingNotification_NotFound() {
      Notification notification = new Notification();
      notification.setId(777L);
      notification.setType("ALERT");
      LocalDateTime time = LocalDateTime.of(2023, 4, 15, 10, 30);
      notification.setTime(time);
      notification.setClickable(false);
      notification.setUnread(false);
      notification.setData("Old Data");
      User user = new User();
      user.setId(88L);
      notification.setUser(user);

      String updateSql = "UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?";
      when(jdbcTemplate.update(eq(updateSql),
              eq(notification.getType()),
              eq(Timestamp.valueOf(notification.getTime())),
              eq(notification.isClickable()),
              eq(notification.isUnread()),
              eq(notification.getData()),
              eq(notification.getUser().getId()),
              eq(notification.getId())
      )).thenReturn(0);

      Notification result = repository.save(notification);
      assertEquals(777L, result.getId());
    }

    @Test
    @DisplayName("Should propagate DataAccessException when update fails")
    public void testSave_DataAccessException() {
      Notification notification = new Notification();
      notification.setId(777L);
      notification.setType("ALERT");
      notification.setTime(LocalDateTime.now());
      notification.setClickable(false);
      notification.setUnread(false);
      notification.setData("Data");
      User user = new User();
      user.setId(88L);
      notification.setUser(user);

      String updateSql = "UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?";
      when(jdbcTemplate.update(eq(updateSql),
              any(), any(), any(), any(), any(), any(), any()))
              .thenThrow(new DataAccessException("Update failed") {});

      DataAccessException ex = assertThrows(DataAccessException.class, () ->
              repository.save(notification));
      assertTrue(ex.getMessage().contains("Update failed"));
    }
  }

  @Nested
  @DisplayName("NotificationRowMapper Tests")
  class NotificationRowMapperTests {
    @Test
    @DisplayName("Should correctly map a ResultSet row to a Notification entity")
    public void testNotificationRowMapper() throws Exception {
      java.lang.reflect.Field field = NotificationRepository.class.getDeclaredField("notificationRowMapper");
      field.setAccessible(true);
      @SuppressWarnings("unchecked")
      RowMapper<Notification> mapper = (RowMapper<Notification>) field.get(repository);

      java.sql.ResultSet rs = mock(java.sql.ResultSet.class);
      when(rs.getLong("id")).thenReturn(500L);
      when(rs.getString("type")).thenReturn("INFO");
      Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2023, 4, 15, 15, 0));
      when(rs.getTimestamp("time")).thenReturn(ts);
      when(rs.getBoolean("clickable")).thenReturn(true);
      when(rs.getBoolean("unread")).thenReturn(false);
      when(rs.getString("data")).thenReturn("Row Data");
      when(rs.getLong("user_id")).thenReturn(123L);

      Notification notification = mapper.mapRow(rs, 0);
      assertEquals(500L, notification.getId());
      assertEquals("INFO", notification.getType());
      assertEquals(ts.toLocalDateTime(), notification.getTime());
      assertTrue(notification.isClickable());
      assertFalse(notification.isUnread());
      assertEquals("Row Data", notification.getData());
      assertNotNull(notification.getUser());
      assertEquals(123L, notification.getUser().getId());
    }
  }
}

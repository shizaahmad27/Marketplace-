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

  // ------------------------------------------------------
  // Tests for findByUserIdOrderByTimeDesc(Long userId)
  // ------------------------------------------------------

  @Test
  public void testFindByUserIdOrderByTimeDesc_NullUserId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            repository.findByUserIdOrderByTimeDesc(null)
    );
    assertEquals("User ID cannot be null", ex.getMessage());
  }

  @Test
  public void testFindByUserIdOrderByTimeDesc_Success() {
    Long userId = 10L;
    String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY time DESC";
    // Prepare a list with one notification.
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

    when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(userId))).thenReturn(notifications);

    List<Notification> result = repository.findByUserIdOrderByTimeDesc(userId);
    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(100L, result.get(0).getId());
  }

  @Test
  public void testFindByUserIdOrderByTimeDesc_DataAccessException() {
    Long userId = 10L;
    String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY time DESC";
    when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(userId)))
            .thenThrow(new DataAccessException("Query failed") {});

    DataAccessException ex = assertThrows(DataAccessException.class,
            () -> repository.findByUserIdOrderByTimeDesc(userId));
    assertTrue(ex.getMessage().contains("Query failed"));
  }

  // ------------------------------------------------------
  // Tests for findById(Long id)
  // ------------------------------------------------------

  @Test
  public void testFindById_NullId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            repository.findById(null)
    );
    assertEquals("Notification ID cannot be null", ex.getMessage());
  }

  @Test
  public void testFindById_NotFound() {
    Long id = 20L;
    String sql = "SELECT * FROM notification WHERE id = ?";
    // Use a LinkedList so that getFirst() is available.
    List<Notification> emptyList = new LinkedList<>();
    when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(id))).thenReturn(emptyList);

    Optional<Notification> result = repository.findById(id);
    assertFalse(result.isPresent());
  }

  @Test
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
  public void testFindById_DataAccessException() {
    Long id = 20L;
    String sql = "SELECT * FROM notification WHERE id = ?";
    when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq(id)))
            .thenThrow(new DataAccessException("DB error") {});
    DataAccessException ex = assertThrows(DataAccessException.class,
            () -> repository.findById(id));
    assertTrue(ex.getMessage().contains("DB error"));
  }

  // ------------------------------------------------------
  // Tests for save(Notification notification)
  // ------------------------------------------------------

  @Test
  public void testSave_NullNotification() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            repository.save(null)
    );
    assertEquals("Notification cannot be null", ex.getMessage());
  }

  @Test
  public void testSave_NullNotificationUser() {
    Notification notification = new Notification();
    notification.setType("INFO");
    notification.setTime(LocalDateTime.now());
    // User is not set.
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            repository.save(notification)
    );
    assertEquals("Notification user ID cannot be null", ex.getMessage());
  }

  @Test
  public void testSave_NullNotificationType() {
    Notification notification = new Notification();
    User user = new User();
    user.setId(10L);
    notification.setUser(user);
    // Type is null.
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            repository.save(notification)
    );
    assertEquals("Notification type cannot be null", ex.getMessage());
  }

  @Test
  public void testSave_InsertNewNotification_Success() throws Exception {
    // Prepare a new Notification (id is null)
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

    // Capture the PreparedStatementCreator lambda passed to jdbcTemplate.update.
    ArgumentCaptor<PreparedStatementCreator> pscCaptor =
            ArgumentCaptor.forClass(PreparedStatementCreator.class);
    // Stub the update call to simulate key generation.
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

    // Now simulate the execution of the lambda.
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
  public void testSave_UpdateExistingNotification_Success() {
    // Prepare an existing Notification (id is not null)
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

    // Simulate update returns a positive row count.
    when(jdbcTemplate.update(eq("UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?"),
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
  public void testSave_UpdateExistingNotification_NotFound() {
    // Prepare an existing Notification (id is not null)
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

    // Simulate update returning 0 rows (not found)
    when(jdbcTemplate.update(eq("UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?"),
            eq(notification.getType()),
            eq(Timestamp.valueOf(notification.getTime())),
            eq(notification.isClickable()),
            eq(notification.isUnread()),
            eq(notification.getData()),
            eq(notification.getUser().getId()),
            eq(notification.getId())
    )).thenReturn(0);

    // Even if update returns 0, the repository still returns the notification.
    Notification result = repository.save(notification);
    assertEquals(777L, result.getId());
  }

  @Test
  public void testSave_DataAccessException() {
    // Prepare a Notification for update.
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

    when(jdbcTemplate.update(eq("UPDATE notification SET type = ?, time = ?, clickable = ?, unread = ?, data = ?, user_id = ? WHERE id = ?"),
            any(), any(), any(), any(), any(), any(), any()))
            .thenThrow(new DataAccessException("Update failed") {});
    DataAccessException ex = assertThrows(DataAccessException.class, () ->
            repository.save(notification));
    assertTrue(ex.getMessage().contains("Update failed"));
  }

  // ------------------------------------------------------
  // Tests for update(Notification) path (invoked via save)
  // ------------------------------------------------------
  // The update is called internally in save() for notifications with an ID.
  // We have covered success and exception cases above.

  // ------------------------------------------------------
  // Tests for notificationRowMapper via reflection
  // ------------------------------------------------------
  @Test
  public void testNotificationRowMapper() throws Exception {
    // Access the private notificationRowMapper field
    java.lang.reflect.Field field = NotificationRepository.class.getDeclaredField("notificationRowMapper");
    field.setAccessible(true);
    @SuppressWarnings("unchecked")
    RowMapper<Notification> mapper = (RowMapper<Notification>) field.get(repository);

    // Prepare a mock ResultSet with expected columns.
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


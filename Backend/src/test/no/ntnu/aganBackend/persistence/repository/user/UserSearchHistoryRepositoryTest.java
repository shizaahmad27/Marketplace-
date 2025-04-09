package no.ntnu.aganBackend.persistence.repository.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

import no.ntnu.aganBackend.model.entity.user.UserSearchHistory;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@ExtendWith(MockitoExtension.class)
public class UserSearchHistoryRepositoryTest {

  @InjectMocks
  private UserSearchHistoryRepository repository;

  @Mock
  private JdbcTemplate jdbcTemplate;

  // =====================================================
  // Tests for saveSearchHistory(UserSearchHistory)
  // =====================================================

  @Test
  public void testSaveSearchHistory_NullParameter() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> repository.saveSearchHistory(null));
    assertEquals("Search history cannot be null", ex.getMessage());
  }

  @Test
  public void testSaveSearchHistory_Success() throws Exception {
    // Prepare a valid UserSearchHistory object.
    UserSearchHistory history = new UserSearchHistory();
    history.setUserId(1);
    history.setSearchQuery("test query");
    history.setSearchTimestamp(LocalDateTime.of(2023, 4, 15, 10, 30));

    // Capture the PreparedStatementCreator lambda.
    ArgumentCaptor<org.springframework.jdbc.core.PreparedStatementCreator> pscCaptor =
            ArgumentCaptor.forClass(org.springframework.jdbc.core.PreparedStatementCreator.class);

    // Stub jdbcTemplate.update(...) to simulate key generation.
    doAnswer(invocation -> {
      KeyHolder keyHolder = invocation.getArgument(1);
      Map<String, Object> keyMap = new HashMap<>();
      keyMap.put("GENERATED_KEY", 42);
      ((GeneratedKeyHolder) keyHolder).getKeyList().add(keyMap);
      return 1;
    }).when(jdbcTemplate).update(pscCaptor.capture(), any(KeyHolder.class));

    Long generatedId = repository.saveSearchHistory(history);
    assertEquals(42L, generatedId);

    // Now test the lambda: simulate PreparedStatement creation.
    org.springframework.jdbc.core.PreparedStatementCreator psc = pscCaptor.getValue();
    Connection connection = mock(Connection.class);
    PreparedStatement ps = mock(PreparedStatement.class);
    String expectedSql = "INSERT INTO user_search_history (user_id, search_query, search_timestamp) VALUES (?, ?, ?)";
    when(connection.prepareStatement(eq(expectedSql), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(ps);

    psc.createPreparedStatement(connection);

    // Verify that the SQL is correct and parameters are set in proper order.
    verify(connection).prepareStatement(eq(expectedSql), eq(Statement.RETURN_GENERATED_KEYS));
    verify(ps).setInt(eq(1), eq(history.getUserId()));
    verify(ps).setString(eq(2), eq(history.getSearchQuery()));
    verify(ps).setTimestamp(eq(3), eq(Timestamp.valueOf(history.getSearchTimestamp())));
  }

  @Test
  public void testSaveSearchHistory_Exception() {
    UserSearchHistory history = new UserSearchHistory();
    history.setUserId(1);
    history.setSearchQuery("fail query");
    history.setSearchTimestamp(LocalDateTime.now());

    when(jdbcTemplate.update(any(), any(KeyHolder.class)))
            .thenThrow(new RuntimeException("Insert error"));

    RepositoryException ex = assertThrows(RepositoryException.class,
            () -> repository.saveSearchHistory(history));
    assertTrue(ex.getMessage().contains("Insert error"));
  }

  // =====================================================
  // Tests for findByUserIdOrderBySearchTimestampDesc(Integer)
  // =====================================================

  @Test
  public void testFindByUserIdOrderBySearchTimestampDesc_NullUserId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> repository.findByUserIdOrderBySearchTimestampDesc(null));
    assertEquals("User ID cannot be null", ex.getMessage());
  }

  @Test
  public void testFindByUserIdOrderBySearchTimestampDesc_Success() throws RepositoryException {
    Integer userId = 1;
    String sql = "SELECT * FROM user_search_history WHERE user_id = ? ORDER BY search_timestamp DESC";

    // Prepare simulated result set: a list of maps (each map is a row).
    List<Map<String, Object>> results = new ArrayList<>();
    Map<String, Object> row = new HashMap<>();
    row.put("id", 10);
    row.put("user_id", 1);
    row.put("search_query", "query1");
    Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2023, 4, 15, 12, 0));
    row.put("search_timestamp", ts);
    results.add(row);

    when(jdbcTemplate.queryForList(eq(sql), eq(userId))).thenReturn(results);
    List<UserSearchHistory> historyList = repository.findByUserIdOrderBySearchTimestampDesc(userId);
    assertEquals(1, historyList.size());
    UserSearchHistory history = historyList.get(0);
    assertEquals(10, history.getId());
    assertEquals(1, history.getUserId());
    assertEquals("query1", history.getSearchQuery());
    assertEquals(ts.toLocalDateTime(), history.getSearchTimestamp());
  }

  @Test
  public void testFindByUserIdOrderBySearchTimestampDesc_Exception() {
    Integer userId = 1;
    String sql = "SELECT * FROM user_search_history WHERE user_id = ? ORDER BY search_timestamp DESC";
    when(jdbcTemplate.queryForList(eq(sql), eq(userId))).thenThrow(new RuntimeException("Query error"));
    RepositoryException ex = assertThrows(RepositoryException.class,
            () -> repository.findByUserIdOrderBySearchTimestampDesc(userId));
    assertTrue(ex.getMessage().contains("Query error"));
  }

  // =====================================================
  // Tests for convertToUserSearchHistoryList(List<Map<String,Object>>)
  // =====================================================
  // We invoke this private method via reflection.

  @Test
  public void testConvertToUserSearchHistoryList_NullResults() throws Exception {
    Method method = UserSearchHistoryRepository.class.getDeclaredMethod("convertToUserSearchHistoryList", List.class);
    method.setAccessible(true);
    @SuppressWarnings("unchecked")
    List<UserSearchHistory> list = (List<UserSearchHistory>) method.invoke(repository, (Object) null);
    assertTrue(list.isEmpty());
  }

  @Test
  public void testConvertToUserSearchHistoryList_Success() throws Exception {
    List<Map<String, Object>> results = new ArrayList<>();
    Map<String, Object> row = new HashMap<>();
    row.put("id", 20);
    row.put("user_id", 2);
    row.put("search_query", "example query");
    Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2023, 4, 15, 14, 30));
    row.put("search_timestamp", ts);
    results.add(row);

    Method method = UserSearchHistoryRepository.class.getDeclaredMethod("convertToUserSearchHistoryList", List.class);
    method.setAccessible(true);
    @SuppressWarnings("unchecked")
    List<UserSearchHistory> list = (List<UserSearchHistory>) method.invoke(repository, results);
    assertEquals(1, list.size());
    UserSearchHistory history = list.get(0);
    assertEquals(20, history.getId());
    assertEquals(2, history.getUserId());
    assertEquals("example query", history.getSearchQuery());
    assertEquals(ts.toLocalDateTime(), history.getSearchTimestamp());
  }

  @Test
  public void testConvertToUserSearchHistoryList_RowConversionException() throws Exception {
    // Prepare a row that will cause an exception during conversion.
    // For example, putting an invalid type for search_timestamp.
    List<Map<String, Object>> results = new ArrayList<>();
    Map<String, Object> row = new HashMap<>();
    row.put("id", 30);
    row.put("user_id", 3);
    row.put("search_query", "bad query");
    // Instead of a Timestamp, we provide a String.
    row.put("search_timestamp", "not a timestamp");
    results.add(row);

    Method method = UserSearchHistoryRepository.class.getDeclaredMethod("convertToUserSearchHistoryList", List.class);
    method.setAccessible(true);
    @SuppressWarnings("unchecked")
    List<UserSearchHistory> list = (List<UserSearchHistory>) method.invoke(repository, results);
    // The exception is caught, so this row should be skipped.
    assertTrue(list.isEmpty());
  }
}

package no.ntnu.aganBackend.persistence.repository.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.*;

import no.ntnu.aganBackend.model.entity.user.User;

import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@ExtendWith(MockitoExtension.class)
public class UserRepositoryTest {

  @InjectMocks
  private UserRepository repository;

  @Mock
  private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

  // ================================================
  // Tests for updateProfilePictureData(Long, byte[], String)
  // ================================================

  @Test
  public void testUpdateProfilePictureData_NullUserId() throws RepositoryException {
    // When userId is null, the method should return false.
    Boolean result = repository.updateProfilePictureData(null, new byte[]{1, 2, 3}, "image/png");
    assertFalse(result);
  }

  @Test
  public void testUpdateProfilePictureData_NullProfileData() throws RepositoryException {
    // When profileData is null, the method should return false.
    Boolean result = repository.updateProfilePictureData(1L, null, "image/png");
    assertFalse(result);
  }

  @Test
  public void testUpdateProfilePictureData_Success() throws RepositoryException {
    byte[] data = new byte[]{1, 2, 3};
    Long userId = 1L;
    String profileType = "image/png";
    String sql = "UPDATE users SET profile_data = ?, profile_data_type = ? WHERE id = ?";
    // Simulate a successful update returning 1 row affected.
    when(jdbcTemplate.update(eq(sql), eq(data), eq(profileType), eq(userId))).thenReturn(1);
    Boolean result = repository.updateProfilePictureData(userId, data, profileType);
    assertTrue(result);
  }

  @Test
  public void testUpdateProfilePictureData_NoRowsUpdated() throws RepositoryException {
    byte[] data = new byte[]{1, 2, 3};
    Long userId = 1L;
    String profileType = "image/png";
    String sql = "UPDATE users SET profile_data = ?, profile_data_type = ? WHERE id = ?";
    // Simulate update returning 0 rows.
    when(jdbcTemplate.update(eq(sql), eq(data), eq(profileType), eq(userId))).thenReturn(0);
    Boolean result = repository.updateProfilePictureData(userId, data, profileType);
    assertFalse(result);
  }

  @Test
  public void testUpdateProfilePictureData_DataAccessException() {
    byte[] data = new byte[]{1, 2, 3};
    Long userId = 1L;
    String profileType = "image/png";
    String sql = "UPDATE users SET profile_data = ?, profile_data_type = ? WHERE id = ?";
    when(jdbcTemplate.update(eq(sql), eq(data), eq(profileType), eq(userId)))
            .thenThrow(new DataAccessException("DB error"){});
    RepositoryException ex = assertThrows(RepositoryException.class, () ->
            repository.updateProfilePictureData(userId, data, profileType));
    assertEquals("Error updating profile picture in database", ex.getMessage());
  }

  @Test
  public void testUpdateProfilePictureData_UnexpectedException() {
    byte[] data = new byte[]{1, 2, 3};
    Long userId = 1L;
    String profileType = "image/png";
    String sql = "UPDATE users SET profile_data = ?, profile_data_type = ? WHERE id = ?";
    when(jdbcTemplate.update(eq(sql), eq(data), eq(profileType), eq(userId)))
            .thenThrow(new RuntimeException("Unexpected"));
    RepositoryException ex = assertThrows(RepositoryException.class, () ->
            repository.updateProfilePictureData(userId, data, profileType));
    assertEquals("Unexpected error updating profile picture", ex.getMessage());
  }


  // ================================================
  // Tests for registerUser(User)
  // ================================================

  @Test
  public void testRegisterUser_Success() throws RepositoryException {
    // Prepare a valid user.
    User user = new User();
    user.setFirstname("John");
    user.setLastname("Doe");
    user.setUsername("jdoe");
    user.setEmail("jdoe@example.com");
    user.setPassword("secret");
    user.setRole(Role.USER);

    // Simulate key generation.
    doAnswer(invocation -> {
      KeyHolder keyHolder = invocation.getArgument(1);
      Map<String, Object> keyMap = new HashMap<>();
      keyMap.put("GENERATED_KEY", 100L);
      ((GeneratedKeyHolder) keyHolder).getKeyList().add(keyMap);
      return 1;
    }).when(jdbcTemplate).update(any(), any(KeyHolder.class));

    Long userId = repository.registerUser(user);
    assertNotNull(userId);
    assertEquals(100L, userId);
  }

  @Test
  public void testRegisterUser_DataAccessException() {
    User user = new User();
    user.setFirstname("Jane");
    user.setLastname("Doe");
    user.setUsername("jdoe2");
    user.setEmail("jdoe2@example.com");
    user.setPassword("secret");
    user.setRole(Role.USER);

    when(jdbcTemplate.update(any(), any(KeyHolder.class)))
            .thenThrow(new DataAccessException("DB error"){});
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.registerUser(user));
    assertEquals("Error saving user to database", ex.getMessage());
  }

  @Test
  public void testRegisterUser_UnexpectedException() {
    User user = new User();
    user.setFirstname("Jane");
    user.setLastname("Doe");
    user.setUsername("jdoe2");
    user.setEmail("jdoe2@example.com");
    user.setPassword("secret");
    user.setRole(Role.USER);

    when(jdbcTemplate.update(any(), any(KeyHolder.class)))
            .thenThrow(new RuntimeException("Unexpected"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.registerUser(user));
    assertEquals("Unexpected error saving user", ex.getMessage());
  }


  // ================================================
  // Tests for findUserById(Long)
  // ================================================

  @Test
  public void testFindUserById_Success() throws Exception {
    Long id = 10L;
    String sql = "SELECT * FROM users WHERE id = ?; ";
    User user = new User();
    user.setId(id);
    user.setFirstname("John");
    user.setLastname("Doe");
    user.setUsername("jdoe");
    user.setPassword("secret");
    user.setEmail("jdoe@example.com");
    user.setRole(Role.USER);
    user.setProfileData(null);
    user.setProfileDataType(null);

    when(jdbcTemplate.queryForObject(eq(sql), any(Object[].class), any(RowMapper.class)))
            .thenReturn(user);
    User result = repository.findUserById(id);
    assertNotNull(result);
    assertEquals(id, result.getId());
  }

  @Test
  public void testFindUserById_NotFound() {
    Long id = 10L;
    String sql = "SELECT * FROM users WHERE id = ?; ";
    // Simulate throwing UserNotFoundException from jdbcTemplate.
    when(jdbcTemplate.queryForObject(eq(sql), any(Object[].class), any(RowMapper.class)))
            .thenThrow(new UserNotFoundException("Not found"));
    UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> repository.findUserById(id));
    assertTrue(ex.getMessage().contains("User with id " + id + " not found"));
  }


  // ================================================
  // Tests for editRoleByID(Long, Role)
  // ================================================

  @Test
  public void testEditRoleByID_Success() throws Exception {
    Long userId = 20L;
    Role newRole = Role.ADMIN;
    String sql = "UPDATE users SET role = ? WHERE id = ?; ";
    when(jdbcTemplate.update(eq(sql), eq(newRole.toString()), eq(userId))).thenReturn(1);
    Boolean result = repository.editRoleByID(userId, newRole);
    assertTrue(result);
  }

  @Test
  public void testEditRoleByID_UserNotFoundException() {
    Long userId = 20L;
    Role newRole = Role.ADMIN;
    String sql = "UPDATE users SET role = ? WHERE id = ?; ";
    when(jdbcTemplate.update(eq(sql), eq(newRole.toString()), eq(userId)))
            .thenThrow(new UserNotFoundException("User not found"));
    UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> repository.editRoleByID(userId, newRole));
    assertTrue(ex.getMessage().contains("User with id " + userId + " not found"));
  }


  // ================================================
  // Tests for findUserByEmail(String)
  // ================================================

  @Test
  public void testFindUserByEmail_Found() {
    String email = "test@example.com";
    User user = new User();
    user.setEmail(email);
    List<User> users = Collections.singletonList(user);
    when(jdbcTemplate.query(eq("SELECT * FROM users WHERE email = ?"), any(RowMapper.class), eq(email)))
            .thenReturn(users);
    User result = repository.findUserByEmail(email);
    assertNotNull(result);
    assertEquals(email, result.getEmail());
  }

  @Test
  public void testFindUserByEmail_NotFound() {
    String email = "test@example.com";
    when(jdbcTemplate.query(eq("SELECT * FROM users WHERE email = ?"), any(RowMapper.class), eq(email)))
            .thenReturn(Collections.emptyList());
    User result = repository.findUserByEmail(email);
    assertNull(result);
  }

  // existsByEmail simply uses findUserByEmail; so we test it here.

  @Test
  public void testExistsByEmail_True() {
    String email = "exists@example.com";
    User user = new User();
    user.setEmail(email);
    List<User> users = Collections.singletonList(user);
    when(jdbcTemplate.query(eq("SELECT * FROM users WHERE email = ?"), any(RowMapper.class), eq(email)))
            .thenReturn(users);
    Boolean exists = repository.existsByEmail(email);
    assertTrue(exists);
  }

  @Test
  public void testExistsByEmail_False() {
    String email = "nonexistent@example.com";
    when(jdbcTemplate.query(eq("SELECT * FROM users WHERE email = ?"), any(RowMapper.class), eq(email)))
            .thenReturn(Collections.emptyList());
    Boolean exists = repository.existsByEmail(email);
    assertFalse(exists);
  }

  // ================================================
  // Tests for findAllUsers()
  // ================================================

  @Test
  public void testFindAllUsers_Success() throws Exception {
    List<User> users = new ArrayList<>();
    User user = new User();
    user.setId(1L);
    users.add(user);
    when(jdbcTemplate.query(eq("SELECT * FROM users;"), any(RowMapper.class))).thenReturn(users);
    List<User> result = repository.findAllUsers();
    assertEquals(users, result);
  }

  @Test
  public void testFindAllUsers_Exception() {
    when(jdbcTemplate.query(eq("SELECT * FROM users;"), any(RowMapper.class)))
            .thenThrow(new UserNotFoundException("Query failed"));
    UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> repository.findAllUsers());
    assertTrue(ex.getMessage().contains("Unexpected error retrieving users"));
  }

  // ================================================
  // Tests for updateUser(User)
  // ================================================

  @Test
  public void testUpdateUser_Success() throws RepositoryException {
    // Prepare a valid user.
    User user = new User();
    user.setId(30L);
    user.setFirstname("Alice");
    user.setLastname("Smith");
    user.setUsername("asmith");
    user.setPassword("pass");
    // Simulate one row updated.
    when(jdbcTemplate.update(eq("UPDATE users SET firstname = ?, lastname = ?, username = ?, password = ? WHERE id = ?"),
            eq(user.getFirstname()), eq(user.getLastname()), eq(user.getUsername()),
            eq(user.getPassword()), eq(user.getId()))).thenReturn(1);
    Boolean result = repository.updateUser(user);
    assertTrue(result);
  }

  @Test
  public void testUpdateUser_DataAccessException() {
    User user = new User();
    user.setId(30L);
    user.setFirstname("Alice");
    user.setLastname("Smith");
    user.setUsername("asmith");
    user.setPassword("pass");
    when(jdbcTemplate.update(eq("UPDATE users SET firstname = ?, lastname = ?, username = ?, password = ? WHERE id = ?"),
            eq(user.getFirstname()), eq(user.getLastname()), eq(user.getUsername()),
            eq(user.getPassword()), eq(user.getId()))).thenThrow(new DataAccessException("DB error") {});
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.updateUser(user));
    assertEquals("Error updating user in database", ex.getMessage());
  }

  @Test
  public void testUpdateUser_UnexpectedException() {
    User user = new User();
    user.setId(30L);
    user.setFirstname("Alice");
    user.setLastname("Smith");
    user.setUsername("asmith");
    user.setPassword("pass");
    when(jdbcTemplate.update(eq("UPDATE users SET firstname = ?, lastname = ?, username = ?, password = ? WHERE id = ?"),
            eq(user.getFirstname()), eq(user.getLastname()), eq(user.getUsername()),
            eq(user.getPassword()), eq(user.getId()))).thenThrow(new RuntimeException("Oops"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.updateUser(user));
    assertEquals("Unexpected error updating user", ex.getMessage());
  }

  @Test
  public void testRegisterUser_PreparedStatementLambda() throws Exception {
    // Prepare a valid user.
    User user = new User();
    user.setFirstname("John");
    user.setLastname("Doe");
    user.setUsername("jdoe");
    user.setEmail("jdoe@example.com");
    user.setPassword("secret");
    user.setRole(Role.USER);

    // Capture the PreparedStatementCreator lambda passed to jdbcTemplate.update.
    ArgumentCaptor<PreparedStatementCreator> pscCaptor =
            ArgumentCaptor.forClass(PreparedStatementCreator.class);

    // Stub the update call so that when invoked it simulates key generation.
    doAnswer(invocation -> {
      KeyHolder keyHolder = invocation.getArgument(1);
      Map<String, Object> keyMap = new HashMap<>();
      keyMap.put("GENERATED_KEY", 123L);
      ((GeneratedKeyHolder) keyHolder).getKeyList().add(keyMap);
      return 1;
    }).when(jdbcTemplate).update(pscCaptor.capture(), any());

    // Create mocks for Connection and PreparedStatement.
    Connection connection = mock(Connection.class);
    PreparedStatement ps = mock(PreparedStatement.class);
    String expectedSql = "INSERT INTO users (firstname, lastname, username, email, password, role) VALUES (?, ?, ?, ?, ?, ?)";
    when(connection.prepareStatement(eq(expectedSql), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(ps);

    // Act: call registerUser which triggers the lambda.
    Long returnedId = repository.registerUser(user);
    assertEquals(123L, returnedId);

    // Now retrieve and invoke the captured PreparedStatementCreator lambda.
    PreparedStatementCreator psc = pscCaptor.getValue();
    psc.createPreparedStatement(connection);

    // Verify that the connection.prepareStatement was called with the correct SQL and flag.
    verify(connection).prepareStatement(eq(expectedSql), eq(Statement.RETURN_GENERATED_KEYS));

    // Verify that the PreparedStatement receives the correct values.
    verify(ps).setString(eq(1), eq(user.getFirstname()));
    verify(ps).setString(eq(2), eq(user.getLastname()));
    verify(ps).setString(eq(3), eq(user.getUsername()));
    verify(ps).setString(eq(4), eq(user.getEmail()));
    verify(ps).setString(eq(5), eq(user.getPassword()));
    verify(ps).setString(eq(6), eq(user.getRole().toString()));
  }

  // ================================================
  // Tests for deleteUser(Long)
  // ================================================

  @Test
  public void testDeleteUser_Success() throws RepositoryException {
    Long userId = 40L;
    String sql = "DELETE FROM users WHERE id = ?";
    when(jdbcTemplate.update(eq(sql), eq(userId))).thenReturn(1);
    Boolean result = repository.deleteUser(userId);
    assertTrue(result);
  }

  @Test
  public void testDeleteUser_NotFound() throws RepositoryException {
    Long userId = 40L;
    String sql = "DELETE FROM users WHERE id = ?";
    when(jdbcTemplate.update(eq(sql), eq(userId))).thenReturn(0);
    Boolean result = repository.deleteUser(userId);
    assertFalse(result);
  }

  @Test
  public void testDeleteUser_DataAccessException() {
    Long userId = 40L;
    String sql = "DELETE FROM users WHERE id = ?";
    when(jdbcTemplate.update(eq(sql), eq(userId))).thenThrow(new DataAccessException("DB error") {});
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.deleteUser(userId));
    assertEquals("Error deleting user from database", ex.getMessage());
  }

  @Test
  public void testDeleteUser_UnexpectedException() {
    Long userId = 40L;
    String sql = "DELETE FROM users WHERE id = ?";
    when(jdbcTemplate.update(eq(sql), eq(userId))).thenThrow(new RuntimeException("Oops"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.deleteUser(userId));
    assertEquals("Unexpected error deleting user", ex.getMessage());
  }

  // ================================================
  // Tests for userRowMapper (private field) via reflection
  // ================================================
  @Test
  public void testUserRowMapper() throws Exception {
    Field field = UserRepository.class.getDeclaredField("userRowMapper");
    field.setAccessible(true);
    @SuppressWarnings("unchecked")
    RowMapper<User> mapper = (RowMapper<User>) field.get(repository);

    // Create a mock ResultSet with expected column values.
    ResultSet rs = mock(ResultSet.class);
    when(rs.getLong("id")).thenReturn(50L);
    when(rs.getString("firstname")).thenReturn("John");
    when(rs.getString("lastname")).thenReturn("Doe");
    when(rs.getString("username")).thenReturn("jdoe");
    when(rs.getString("password")).thenReturn("secret");
    when(rs.getString("email")).thenReturn("jdoe@example.com");
    when(rs.getString("role")).thenReturn("USER");
    byte[] profile = new byte[]{9,8,7};
    when(rs.getBytes("profile_data")).thenReturn(profile);
    when(rs.getString("profile_data_type")).thenReturn("image/png");

    User user = mapper.mapRow(rs, 0);
    assertEquals(50L, user.getId());
    assertEquals("John", user.getFirstname());
    assertEquals("Doe", user.getLastname());
    assertEquals("jdoe", user.getUsername());
    assertEquals("secret", user.getPassword());
    assertEquals("jdoe@example.com", user.getEmail());
    assertEquals(Role.USER, user.getRole());
    assertArrayEquals(profile, user.getProfileData());
    assertEquals("image/png", user.getProfileDataType());
  }
}

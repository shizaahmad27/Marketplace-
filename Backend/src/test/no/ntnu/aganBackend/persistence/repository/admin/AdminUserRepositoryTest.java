package no.ntnu.aganBackend.persistence.repository.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import no.ntnu.aganBackend.model.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
public class AdminUserRepositoryTest {

  @Mock
  private JdbcTemplate template;

  @InjectMocks
  private AdminUserRepository repository;

  @Nested
  @DisplayName("deleteUserById Tests")
  class DeleteUserByIdTests {

    @Nested
    @DisplayName("Negative Cases")
    class DeleteUserByIdNegative {

      @Test
      @DisplayName("Should throw IllegalArgumentException when user ID is null")
      void testDeleteUserById_NullUserId() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
          repository.deleteUserById(null);
        });
        assertEquals("User ID cannot be null", thrown.getMessage());
      }

      @Test
      @DisplayName("Should return false when no rows are affected (user not found)")
      void testDeleteUserById_NoRowsAffected() {
        Long userId = 1L;
        String sql = "DELETE FROM users WHERE id = ?";
        when(template.update(sql, userId)).thenReturn(0);
        Boolean result = repository.deleteUserById(userId);
        assertFalse(result, "Expected false when no rows are affected (user not found).");
      }

      @Test
      @DisplayName("Should throw DataIntegrityViolationException when dependent records exist")
      void testDeleteUserById_DataIntegrityViolationException() {
        Long userId = 1L;
        String sql = "DELETE FROM users WHERE id = ?";
        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("User has dependent records");
        when(template.update(sql, userId)).thenThrow(exception);
        DataIntegrityViolationException thrown = assertThrows(DataIntegrityViolationException.class, () -> {
          repository.deleteUserById(userId);
        });
        assertTrue(thrown.getMessage().contains("User has dependent records"),
                "Exception message should indicate dependent records error");
      }

      @Test
      @DisplayName("Should throw DataAccessException on generic database error")
      void testDeleteUserById_DataAccessException() {
        Long userId = 1L;
        String sql = "DELETE FROM users WHERE id = ?";
        DataAccessException exception = new DataAccessException("Generic database error") { };
        when(template.update(sql, userId)).thenThrow(exception);
        DataAccessException thrown = assertThrows(DataAccessException.class, () -> {
          repository.deleteUserById(userId);
        });
        assertTrue(thrown.getMessage().contains("Generic database error"),
                "Exception message should indicate a generic database error");
      }
    }

    @Nested
    @DisplayName("Positive Cases")
    class DeleteUserByIdPositive {

      @Test
      @DisplayName("Should return true when deletion is successful")
      void testDeleteUserById_Successful() {
        Long userId = 1L;
        String sql = "DELETE FROM users WHERE id = ?";
        when(template.update(sql, userId)).thenReturn(1);
        Boolean result = repository.deleteUserById(userId);
        assertTrue(result, "Expected true when deletion is successful.");
      }
    }
  }

  @Nested
  @DisplayName("editRoleById Tests")
  class EditRoleByIdTests {

    @Nested
    @DisplayName("Negative Cases")
    class EditRoleByIdNegative {

      @Test
      @DisplayName("Should throw IllegalArgumentException when user ID is null")
      void testEditRoleById_NullUserId() {
        Role newRole = Role.ADMIN;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
          repository.editRoleById(null, newRole);
        });
        assertEquals("User ID cannot be null", thrown.getMessage());
      }

      @Test
      @DisplayName("Should throw IllegalArgumentException when new role is null")
      void testEditRoleById_NullNewRole() {
        Long userId = 1L;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
          repository.editRoleById(userId, null);
        });
        assertEquals("New role cannot be null", thrown.getMessage());
      }

      @Test
      @DisplayName("Should return false when no rows are affected (user not found)")
      void testEditRoleById_NoRowsAffected() {
        Long userId = 1L;
        Role newRole = Role.ADMIN;
        String sql = "UPDATE users SET role = ? WHERE id = ?";
        when(template.update(sql, newRole.toString(), userId)).thenReturn(0);
        Boolean result = repository.editRoleById(userId, newRole);
        assertFalse(result, "Expected false when no rows are affected (user not found).");
      }

      @Test
      @DisplayName("Should throw DataIntegrityViolationException on constraint violation")
      void testEditRoleById_DataIntegrityViolationException() {
        Long userId = 1L;
        Role newRole = Role.ADMIN;
        String sql = "UPDATE users SET role = ? WHERE id = ?";
        DataIntegrityViolationException exception =
                new DataIntegrityViolationException("Constraint violation occurred");
        when(template.update(sql, newRole.toString(), userId)).thenThrow(exception);
        DataIntegrityViolationException thrown = assertThrows(DataIntegrityViolationException.class, () -> {
          repository.editRoleById(userId, newRole);
        });
        assertTrue(thrown.getMessage().contains("Constraint violation occurred"),
                "Exception message should indicate a constraint violation");
      }

      @Test
      @DisplayName("Should throw DataAccessException on generic data access error")
      void testEditRoleById_DataAccessException() {
        Long userId = 1L;
        Role newRole = Role.ADMIN;
        String sql = "UPDATE users SET role = ? WHERE id = ?";
        DataAccessException exception = new DataAccessException("Generic data error") { };
        when(template.update(sql, newRole.toString(), userId)).thenThrow(exception);
        DataAccessException thrown = assertThrows(DataAccessException.class, () -> {
          repository.editRoleById(userId, newRole);
        });
        assertTrue(thrown.getMessage().contains("Generic data error"),
                "Exception message should indicate a generic data error");
      }
    }

    @Nested
    @DisplayName("Positive Cases")
    class EditRoleByIdPositive {

      @Test
      @DisplayName("Should return true when role update is successful")
      void testEditRoleById_Successful() {
        Long userId = 1L;
        Role newRole = Role.ADMIN;
        String sql = "UPDATE users SET role = ? WHERE id = ?";
        when(template.update(sql, newRole.toString(), userId)).thenReturn(1);
        Boolean result = repository.editRoleById(userId, newRole);
        assertTrue(result, "Expected true when role update is successful.");
      }
    }
  }
}

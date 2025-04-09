package no.ntnu.aganBackend.persistence.repository.admin;

import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import no.ntnu.aganBackend.model.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * <h3>Admin User Repository</h3>
 *
 * A repository class for managing user operations that administrators have access to.
 * This includes privileged actions such as deleting users and modifying user roles.
 *
 * @see no.ntnu.aganBackend.model.entity.user.User
 * @see no.ntnu.aganBackend.model.enums.Role
 * @see org.springframework.stereotype.Repository
 * @see org.springframework.jdbc.core.JdbcTemplate
 */

@Repository
public class AdminUserRepository {

  /**
   * JdbcTemplate instance for executing SQL queries against the database.
   */
  @Autowired
  private JdbcTemplate template;


 /**
   * Deletes a user from the database.
   *
   * @param userId the ID of the User to be deleted.
   * @return true if the operation was successful, and false otherwise.
   * @throws IllegalArgumentException if userId is null
   * @throws DataIntegrityViolationException if user has dependent records
   * @throws DataAccessException for other database errors
   */
  public Boolean deleteUserById(Long userId) {
      if (userId == null) {
          RepositoryLogger.logInvalidParameter("user ID cannot be null");
          throw new IllegalArgumentException("User ID cannot be null");
      }

      String sql = "DELETE FROM users WHERE id = ?";
      try {
          int rowsAffected = template.update(sql, userId);
          if (rowsAffected == 0) {
              RepositoryLogger.logEntityNotFound("user", userId);
              return false;
          }
          RepositoryLogger.logEntityDeletion("user", userId);
          return true;
      } catch (DataIntegrityViolationException e) {
          RepositoryLogger.logOperationError("delete user", userId, "User has dependent records: " + e.getMessage());
          throw e;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("delete user", userId, e.getMessage());
          throw e;
      }
  }

  /**
   * Edits role of a User with a given ID. Only admin users can change roles.
   *
   * @param userId  the ID of the User to be found.
   * @param newRole the new role to be set.
   * @return true if the operation was successful, and false otherwise.
   * @throws IllegalArgumentException if userId or newRole is null
   * @throws DataIntegrityViolationException if there's a constraint violation
   * @throws DataAccessException for other database errors
   */
  public Boolean editRoleById(Long userId, Role newRole) {
      if (userId == null) {
          RepositoryLogger.logInvalidParameter("user ID cannot be null");
          throw new IllegalArgumentException("User ID cannot be null");
      }
      if (newRole == null) {
          RepositoryLogger.logInvalidParameter("new role cannot be null");
          throw new IllegalArgumentException("New role cannot be null");
      }

      String sql = "UPDATE users SET role = ? WHERE id = ?";
      try {
          int rowsAffected = template.update(sql, newRole.toString(), userId);
          if (rowsAffected == 0) {
              RepositoryLogger.logEntityNotFound("user", userId);
              return false;
          }
          RepositoryLogger.logEntityUpdate("user", userId, "role updated to " + newRole, "");
          return true;
      } catch (DataIntegrityViolationException e) {
          RepositoryLogger.logOperationError("update role", userId, "Constraint violation: " + e.getMessage());
          throw e;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("update role", userId, e.getMessage());
          throw e;
      }
  }
}





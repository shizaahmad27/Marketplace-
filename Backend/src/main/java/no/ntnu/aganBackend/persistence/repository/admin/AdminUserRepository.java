package no.ntnu.aganBackend.persistence.repository.admin;

import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * A repository class for managing user actions that admin users have access to.
 */
@Repository
public class AdminUserRepository {
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
  @Autowired
  private JdbcTemplate template;

  /**
   * Deletes a user from the database.
   *
   * @param userId the ID of the User to be deleted.
   * @return true if the operation was successful, and false otherwise.
   */

  public Boolean deleteUserById(Long userId) {
    String sql = "DELETE FROM users WHERE id = ?; ";
    try {
      int rowsAffected = template.update(sql, userId);
      if (rowsAffected == 0) {
        logger.info("No user found with id {}", userId);
        return false;
      }
      logger.info("User with id {} is deleted!", userId);
      return true;
    } catch (Exception e) {
      logger.error("Could not delete user with id: {}", userId);
      return false;
    }
  }

  /**
   * Edits role of a User with a given ID. Only admin users can change roles.
   *
   * @param userId  the ID of the User to be found.
   * @param newRole the new role to be set.
   * @return true if the operation was successful, and false otherwise.
   */
  public Boolean editRoleById(Long userId, Role newRole) {
    String sql = "UPDATE users SET role = ? WHERE id = ?; ";
    try {
      logger.info("Role for user with id {} is updated to {}!", userId, newRole);
      return template.update(sql, newRole.toString(), userId) > 0;
    } catch (Exception e) {
      logger.error("Could not update role for user with id: {}", userId);
      return false;
    }
  }
}





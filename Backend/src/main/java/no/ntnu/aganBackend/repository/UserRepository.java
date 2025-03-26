package no.ntnu.aganBackend.repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * <h3>User Repository</h3>
 *
 * A repository class for managing User entities in the database.
 *
 * @see User
 * @see Role
 */
@Repository
public class UserRepository {
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
  @Autowired
  private JdbcTemplate template;
  private final RowMapper<User> userRowMapper = (rs, rowNum) -> new User(
      rs.getLong("id"),
      rs.getString("firstname"),
      rs.getString("lastname"),
      rs.getString("username"),
      rs.getString("password"),
      rs.getString("email"),
      Role.valueOf(rs.getString("role"))
  );

  /**
   * Saves the user to the database.
   *
   * @param user the User entity to be saved.
   * @return the generated ID of the saved user, or null if the operation failed.
   */

  public Long saveUser(User user) {
    String sql =
        "INSERT INTO users (firstname, lastname, username, email, password, role) VALUES (?, ?, ?, ?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, user.getFirstname());
        ps.setString(2, user.getLastname());
        ps.setString(3, user.getUsername());
        ps.setString(4, user.getEmail());
        ps.setString(5, user.getPassword());
        ps.setString(6, user.getRole().toString());
        return ps;
      }, keyHolder);

      Number key = keyHolder.getKey();
      logger.info("User with email {} is saved with ID {}!", user.getEmail(), key.longValue());
      return key.longValue();
    } catch (Exception e) {
      logger.error("Error saving user: {}", user.getEmail(), e);
      return null;
    }
  }


  /**
   * Finds a user in the database matching the given ID.
   *
   * @param id the ID of the User to be found.
   * @return the User entity, or null if not found.
   */
  public User findUserById(Long id) {
    String sql = "SELECT * FROM users WHERE id = ?; ";
    try {
      List<Map<String, Object>> result = template.queryForList(sql, id);

      System.out.println(result.getFirst().get("username").toString());


      logger.info("User with id {} is retrieved!", id);
      return returnUserByList(result);
    } catch (Exception e) {
      logger.error("Could not find user with id: {}", id);
      return null;
    }
  }

  /**
   * Finds a user in the database matching the given username.
   *
   * @param userId      the ID of the User to be found.
   * @param newUsername the new username to be set.
   * @return true if the operation was successful, and false otherwise.
   */

  public Boolean editUsernameById(Long userId, String newUsername) {
    String sql = "UPDATE users SET username = ? WHERE id = ?; ";
    try {
      template.update(sql, newUsername, userId);
      logger.info("Username for user with id {} is updated to {}!", userId, newUsername);
      return true;
    } catch (Exception e) {
      logger.error("Could not update username for user with id: {}", userId);
      return false;
    }
  }

  /**
   * Edits password of a User with a given ID.
   *
   * @param userId      the ID of the User to be found.
   * @param newPassword the new password to be set.
   * @return true if the operation was successful, and false otherwise.
   */

  public Boolean editPasswordById(Long userId, String newPassword) {
    String sql = "UPDATE users SET password = ? WHERE id = ?; ";
    try {
      template.update(sql, newPassword, userId);
      logger.info("Password for user with id {} is updated!", userId);
      return true;
    } catch (Exception e) {
      logger.error("Could not update password for user with id: {}", userId);
      return false;
    }
  }

  /**
   * Edits email of a User with a given ID.
   *
   * @param userId   the ID of the User to be found.
   * @param newEmail the new email to be set.
   * @return true if the operation was successful, and false otherwise.
   */

  public Boolean editEmailByID(Long userId, String newEmail) {
    String sql = "UPDATE users SET email = ? WHERE id = ?; ";
    try {
      template.update(sql, newEmail, userId);
      logger.info("Email for user with id {} is updated to {}!", userId, newEmail);
      return true;
    } catch (Exception e) {
      logger.error("Could not update email for user with id: {}", userId);
      return false;
    }
  }

  /**
   * Edits firstname of a User with a given ID.
   *
   * @param userId       the ID of the User to be found.
   * @param newFirstname the new firstname to be set.
   * @return true if the operation was successful, and false otherwise.
   */

  public Boolean editFirstnameByID(Long userId, String newFirstname) {
    String sql = "UPDATE users SET firstname = ? WHERE id = ?; ";
    try {
      template.update(sql, newFirstname, userId);
      logger.info("Firstname for user with id {} is updated to {}!", userId, newFirstname);
      return true;
    } catch (Exception e) {
      logger.error("Could not update firstname for user with id: {}", userId);
      return false;
    }
  }

  /**
   * Edits lastname of a User with a given ID.
   *
   * @param userId      the ID of the User to be found.
   * @param newLastName the new lastname to be set.
   * @return true if the operation was successful, and false otherwise.
   */

  public Boolean editLastNameByID(Long userId, String newLastName) {
    String sql = "UPDATE users SET lastname = ? WHERE id = ?; ";
    try {
      template.update(sql, newLastName, userId);
      logger.info("Lastname for user with id {} is updated to {}!", userId, newLastName);
      return true;
    } catch (Exception e) {
      logger.error("Could not update lastname for user with id: {}", userId);
      return false;
    }
  }

  /**
   * Edits role of a User with a given ID.
   *
   * @param userId the ID of the User to be found.
   * @param newRole the new role to be set.
   * @return true if the operation was successful, and false otherwise.
   */
  public Boolean editRoleByID(Long userId, Role newRole) {
    String sql = "UPDATE users SET role = ? WHERE id = ?; ";
    try {
      template.update(sql, newRole.toString(), userId);
      logger.info("Role for user with id {} is updated to {}!", userId, newRole);
      return true;
    } catch (Exception e) {
      logger.error("Could not update role for user with id: {}", userId);
      return false;
    }
  }

  /**
   * Finds a user that matches a given email.
   *
   * @param email the email of the user to be found.
   * @return the User entity, or null if none is found.
   */
  public User findUserByEmail(String email) {
    String sql = "SELECT * FROM users WHERE email = ?; ";
    try {
      List<Map<String, Object>> result = template.queryForList(sql, email);

      return returnUserByList(result);
    } catch (NoSuchElementException ne) {
      logger.error("User with email {} does not exist", email);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return null;
  }

  /**
   * Checks if a User with a given email exists in the database.
   *
   * @param email the email of the user to be found.
   * @return true if the User exists, and false otherwise.
   */
  public Boolean existsByEmail(String email) {
    return !(findUserByEmail(email) == null);
  }

  /**
   * Translates a list of maps to a User entity.
   *
   * @param list the list of maps containing user data
   * @return User the user described in the list
   * @throws SQLException if a database access error occurs
   */

  private User returnUserByList(List<Map<String, Object>> list) throws SQLException {
    return new User(
        Long.parseLong(list.getFirst().get("id").toString()),
        list.getFirst().get("firstname").toString(),
        list.getFirst().get("lastname").toString(),
        list.getFirst().get("username").toString(),
        list.getFirst().get("password").toString(),
        list.getFirst().get("email").toString(),
        Role.valueOf(list.getFirst().get("role").toString())
    );
  }
}


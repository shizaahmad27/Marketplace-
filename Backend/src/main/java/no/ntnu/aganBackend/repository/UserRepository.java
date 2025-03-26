package no.ntnu.aganBackend.repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import javax.sql.RowSet;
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
      List<Map<String, Object>> result = template.queryForList(sql,id);

      System.out.println(result.getFirst().get("username").toString());



      logger.info("User with id {} is retrieved!", id);
      return returnUserByList(result);
    } catch (Exception e) {
      logger.error("Could not find user with id: {}", id);
      return null;
    }
  }

  /**
   * Finds a User in the database with a given username.
   * @param username of the User to be found.
   * @return the User entity, or null iif none is found.
   */
  public User findUserByUsername(String username) {
    String sql = "SELECT * FROM users WHERE username = ?; ";
    try {
      List<Map<String, Object>> result = template.queryForList(sql,username);
      logger.info("Retrieving user with username {}", username);

      return returnUserByList(result);
    } catch (NoSuchElementException ne) {
      logger.error("User {} does not exist", username);
    } catch (SQLException se) {
      logger.error("Error retrieving user from database", se);
    }
    return null;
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
      List<Map<String, Object>> result = template.queryForList(sql,email);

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


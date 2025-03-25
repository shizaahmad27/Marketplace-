package no.ntnu.aganBackend.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.utils.JdbcKeyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;


/**
 * <h3>User Repository</h3>
 *
 * A repository class for managing User entities in the database.
 *
 * @see User
 * @see Role
 * @see JdbcKeyUtil

 */

@Repository
public class UserRepository {

  @Value("${spring.datasource.url}")
  private String dbUrl;

  @Value("${spring.datasource.username}")
  private String dbUsername;

  @Value("${spring.datasource.password}")
  private String dbPassword;
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);

  /**
   * Default constructor for UserRepository.
   */

  public UserRepository() {
  }

  /**
   * Saves the user to the database.
   *
   * @param user the User entity to be saved.
   * @return the generated ID of the saved user, or null if the operation failed.
   */

  public Long saveUser(User user) {
    String sql =
        "INSERT INTO users (firstname, lastname, username, email, password, role) VALUES (?, ?, ?, ?, ?, ?)";
    try (Connection conn = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
         PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

      stmt.setString(1, user.getFirstname());
      stmt.setString(2, user.getLastname());
      stmt.setString(3, user.getUsername());
      stmt.setString(4, user.getEmail());
      stmt.setString(5, user.getPassword());
      stmt.setString(6, user.getRole().toString());

      return JdbcKeyUtil.executeUpdateAndReturnKey(conn, stmt);
    } catch (SQLException e) {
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
    String statement = "SELECT * FROM users WHERE id = ?; ";
    try (Connection conn = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);) {
      PreparedStatement ps = conn.prepareStatement(statement);
      ps.setLong(1, id);

      ResultSet rs = ps.executeQuery();

      rs.next();

      logger.info("User with id {} is retrieved!", id);
      return returnUserByResultSet(rs);
    } catch (SQLException e) {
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
    String statement = "SELECT * FROM users WHERE username = ?; ";
    try (Connection conn = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);) {
      PreparedStatement ps = conn.prepareStatement(statement);
      ps.setString(1, username);

      ResultSet rs = ps.executeQuery();

      rs.next();

      logger.info("User with username {} is retrieved!", username);
      return returnUserByResultSet(rs);
    } catch (SQLException e) {
      logger.error("Could not find user with username: {}", username);
      return null;
    }
  }

  /**
   * Finds a user that matches a given email.
   *
   * @param email the email of the user to be found.
   * @return the User entity, or null if none is found.
   */
  public User findUserByEmail(String email) {
    String statement = "SELECT * FROM users WHERE email = ?; ";
    try (Connection conn = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);) {
      PreparedStatement ps = conn.prepareStatement(statement);
      ps.setString(1, email);

      ResultSet rs = ps.executeQuery();

      rs.next();

      logger.info("User with email {} is retrieved!", email);
      return returnUserByResultSet(rs);
    } catch (SQLException e) {
      logger.error("Could not find user with email: {}", email);
      return null;
    }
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
   * Translates a ResultSet to a User entity.
   *
   * @param rs the ResultSet
   * @return User the user described in the result set
   */

  private User returnUserByResultSet(ResultSet rs) throws SQLException {
    return new User(
        rs.getLong("id"),
        rs.getString("firstname"),
        rs.getString("lastname"),
        rs.getString("username"),
        rs.getString("password"),
        rs.getString("email"),
        Role.valueOf(rs.getString("role"))
    );
  }
}


package no.ntnu.aganBackend.persistence.repository.user;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.content.image.ProfileImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;

/**
 * <h3>User Repository</h3>
 *
 * <p> This {@code User Repository} class is responsible for managing user data in the database.
 *  It provides methods to create, read, update, and delete user records. </p>
 *
 *  Responsibility: Manage user data in the database.
 *
 * @see User
 * @see Role
 * @see ProfileImageRepository
 * @see JdbcTemplate
 * @see RowMapper
 */

@Repository
public class UserRepository {

    /**
     * JdbcTemplate for executing SQL queries.
     */
  @Autowired
  private JdbcTemplate template;

  /**
   * UserRowMapper for mapping SQL result sets to User entity objects.
   * Handles column access and type conversions from the database result.
   */

  private final RowMapper<User> userRowMapper = (rs, rowNum) -> new User(
      rs.getLong("id"),
      rs.getString("firstname"),
      rs.getString("lastname"),
      rs.getString("username"),
      rs.getString("password"),
      rs.getString("email"),
      Role.valueOf(rs.getString("role")),
      rs.getBytes("profile_data"),
      rs.getString("profile_data_type")
  );

  /**
   * Updates the profile picture data for a user.
   *
   * @param userId           the ID of the user to update
   * @param profileData      the binary data of the profile picture
   * @param profileDataType  the MIME type of the profile picture
   * @return true if the update was successful, false otherwise
   */

  public Boolean updateProfilePictureData(Long userId, byte[] profileData, String profileDataType) throws RepositoryException {
      if (userId == null || profileData == null) {
          RepositoryLogger.logProfilePictureUpdateError(userId, "userId or profileData is null");
          return false;
      }

      String sql = "UPDATE users SET profile_data = ?, profile_data_type = ? WHERE id = ?";
      try {
          int rowsAffected = template.update(sql, profileData, profileDataType, userId);
          RepositoryLogger.logProfilePictureUpdate(userId, rowsAffected);
          return rowsAffected > 0;
      } catch (DataAccessException e) {
          RepositoryLogger.logProfilePictureUpdateError(userId, "Database error: " + e.getMessage());
          throw new RepositoryException("Error updating profile picture in database");
      } catch (Exception e) {
          RepositoryLogger.logProfilePictureUpdateError(userId, "Unexpected error: " + e.getMessage());
          throw new RepositoryException("Unexpected error updating profile picture");
      }
  }


  /**
   * Saves the user to the database.
   *
   * @param user the User entity to be saved.
   * @return the generated ID of the saved user, or null if the operation failed.
   */

  public Long registerUser(User user) throws RepositoryException {
      String sql = "INSERT INTO users (firstname, lastname, username, email, password, role) VALUES (?, ?, ?, ?, ?, ?)";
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
          Long userId = key.longValue();
          RepositoryLogger.logUserCreation(user.getEmail(), userId);
          return userId;
      } catch (DataAccessException e) {
          RepositoryLogger.logUserCreationError(user.getEmail(), "Database error: " + e.getMessage());
          throw new RepositoryException("Error saving user to database");
      } catch (Exception e) {
          RepositoryLogger.logUserCreationError(user.getEmail(), "Unexpected error: " + e.getMessage());
          throw new RepositoryException("Unexpected error saving user");
      }
  }

  /**
   * Finds a user in the database matching the given ID.
   *
   * @param id the ID of the User to be found.
   * @return the User entity, or null if not found.
   */
  public User findUserById(Long id) throws UserNotFoundException {
    String sql = "SELECT * FROM users WHERE id = ?; ";
    try {
      return template.queryForObject(sql, new Object[]{id}, userRowMapper);
    } catch (UserNotFoundException e) {
      RepositoryLogger.logUserNotFound(id, e.getMessage());
      throw new UserNotFoundException("User with id " + id + " not found.");
    }
  }

  /**
 * Edits role of a User with a given ID.
 *
 * @param userId the ID of the User to be found.
 * @param newRole the new role to be set.
 * @return true if the operation was successful, and false otherwise.
   */

  public Boolean editRoleByID(Long userId, Role newRole) throws UserNotFoundException {
    String sql = "UPDATE users SET role = ? WHERE id = ?; ";
    try {
      template.update(sql, newRole.toString(), userId);
      return true;
    } catch (UserNotFoundException e) {
      RepositoryLogger.logUserNotFound(userId, e.getMessage());
      throw new UserNotFoundException("User with id " + userId + " not found.");
    }
  }

  /**
   * Finds a user that matches a given email.
   *
   * @param email the email of the user to be found.
   * @return the User entity, or null if none is found.
   */
  public User findUserByEmail(String email) throws UserNotFoundException {
    String sql = "SELECT * FROM users WHERE email = ?; ";
    try {
      return template.queryForObject(sql, new Object[]{email}, userRowMapper);
    } catch (UserNotFoundException e) {
      RepositoryLogger.logUserNotFoundByEmail(email, e.getMessage());
      throw new UserNotFoundException("User with email " + email + " not found.");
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
   * Retrieves all users from the database.
   *
   * @return List of all users
   * @throws UserNotFoundException if a database error occurs
   */
  public List<User> findAllUsers() throws UserNotFoundException {
      String sql = "SELECT * FROM users;";
      try {
        return template.query(sql, userRowMapper);
      } catch (UserNotFoundException e) {
        RepositoryLogger.logUserQueryError(e.getMessage());
        throw new UserNotFoundException("Unexpected error retrieving users");
      }
  }

  /**
   * Updates the user in the database.
   * @param user the User entity to be updated.
   * @return true if the update was successful, false otherwise.
   * @throws UserNotFoundException if the user is not found in the database.
   */

public Boolean updateUser(User user) throws RepositoryException {
  RepositoryLogger.checkIfUserIsNull(user);

  String sql = "UPDATE users SET firstname = ?, lastname = ?, username = ?, password = ? WHERE id = ?";
      try {
          int updatedRows = template.update(
              sql,
              user.getFirstname(),
              user.getLastname(),
              user.getUsername(),
              user.getPassword(),
              user.getId()
          );

          if (updatedRows == 0) {
              RepositoryLogger.logUserNotFound(user.getId(), "No user found to update");
              throw new UserNotFoundException("User with id " + user.getId() + " not found");
          }

          return true;
      } catch (DataAccessException e) {
        RepositoryLogger.logUserUpdateDatabaseError(user.getId(), e.getMessage());
          throw new RepositoryException("Error updating user in database");
      } catch (Exception e) {
        RepositoryLogger.logUserUpdateUnexpectedError(user.getId(), e.getMessage());
          throw new RepositoryException("Unexpected error updating user");
      }
  }
/**
 * Deletes a user from the database.
 *
 * @param userId the ID of the user to be deleted.
 * @return true if the deletion was successful, false otherwise.
 * @throws RepositoryException if a database error occurs
 */
public Boolean deleteUser(Long userId) throws RepositoryException {
  RepositoryLogger.checkIfUserIdIsNull(userId);

    String sql = "DELETE FROM users WHERE id = ?";
    try {
        int rowsAffected = template.update(sql, userId);
        if (rowsAffected > 0) {
            return true;
        } else {
            RepositoryLogger.logUserDeletionNotFound(userId);
            return false;
        }
    } catch (DataAccessException e) {
        RepositoryLogger.logUserDeletionDatabaseError(userId, e.getMessage());
        throw new RepositoryException("Error deleting user from database");
    } catch (Exception e) {
        RepositoryLogger.logUserDeletionError(userId, e.getMessage());
        throw new RepositoryException("Unexpected error deleting user");
    }
}
}


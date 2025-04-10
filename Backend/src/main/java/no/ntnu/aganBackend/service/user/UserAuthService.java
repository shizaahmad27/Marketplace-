package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 * <h3>UserAuthService</h3>
 * <p>Service class responsible for user authentication operations.</p>
 *
 * <p>This service provides methods to register users, authenticate logins,
 * update user profiles, and manage user accounts in the system.</p>
 *
 * Responsibility: Manages user authentication, registration, and account operations,
 * acting as an intermediary between controllers and the user repository.
 *
 * @see {@code User} The entity class this service manages
 * @see {@code UserRepository} The repository this service uses for data access
 * @see {@code CustomUserDetailsService} The service that loads user details for authentication
 */
@Service
public class UserAuthService {

  /**
   * Logger for logging authentication-related messages and errors.
   */
  private static final Logger logger = LoggerFactory.getLogger(UserAuthService.class);

  /**
   * Repository for accessing and managing user data in the database.
   */
  private final UserRepository userRepository;

  /**
   * Service that implements UserDetailsService for loading user-specific data.
   * Used by Spring Security to load user details during authentication.
   */
  private final CustomUserDetailsService userDetailsService;

  /**
   * Encoder for hashing and validating passwords to ensure secure storage.
   */
  private final PasswordEncoder passwordEncoder;


  /**
   * Instantiates a new User auth service.
   *
   * @param userRepository  the user repository
   * @param passwordEncoder the password encoder
   */
  @Autowired
  public UserAuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;

    this.userDetailsService = new CustomUserDetailsService(userRepository);
  }

  /**
   * Register user.
   *
   * @param firstname the firstname
   * @param lastname  the lastname
   * @param username  the username
   * @param password  the password
   * @param email     the email
   */
  @Transactional
  public void registerUser(String firstname, String lastname, String username, String password,
                           String email) {

    existsByEmail(email);

    String hashedPassword = passwordEncoder.encode(password);
    User user = new User(null, firstname, lastname, username, hashedPassword, email, Role.USER, null, null);

    try {
      Long generatedId = userRepository.registerUser(user);
      user.setId(generatedId);
      logger.info("User registered successfully with id: {} for email: {}", generatedId, email);
    } catch (RepositoryException e) {
      logger.error("User registration failed for email {}: {}", email, e.getMessage());
    }
  }

  /**
   * Checks if the user exists by their email address
   *
   * @param email the email of the user.
   */
  private void existsByEmail(String email) {
    if (userRepository.existsByEmail(email)) {
      logger.warn("Attempted registration with an email already in use: {}", email);
        throw new IllegalArgumentException("Email already in use");
    }
  }

  /**
   * Login user.
   * @param email the email of the user to  log in
   * @param password the password of the user
   * @return the User with full details
   */

  public User login(String email, String password) {
    try {
      UserDetails userDetails = userDetailsService.loadUserByUsername(email);
      if (!passwordEncoder.matches(password, userDetails.getPassword())) {
        throw new IllegalArgumentException("Invalid password");
      }
      if (!userRepository.existsByEmail(email)) {
        throw new IllegalArgumentException("User with email " + email + " does not exist");
      }
      return userRepository.findUserByEmail(email);
    } catch (Exception e) {
      logger.error("Login failed for email: {}", email);
      throw new IllegalArgumentException("Login failed");
    }
  }

  /**
   * Update user profile.
   *
   * @param user The user with updated information
   * @return true if update was successful, false otherwise
   */
  public boolean updateUser(User user) {
    try{
      return userRepository.updateUser(user);
    } catch (RepositoryException e) {
      logger.error("User not found: {}", e.getMessage());
    }
    return false;
  }

  /**
   * Delete user.
   *
   * @param userId the user id
   * @return true if delete was successful, false otherwise
   */
  public boolean deleteUser(Long userId) {
     try {
          return userRepository.deleteUser(userId);
      } catch (RepositoryException e) {
          logger.error("Error deleting user with ID {}: {}", userId, e.getMessage());
          return false;
      }
  }
}

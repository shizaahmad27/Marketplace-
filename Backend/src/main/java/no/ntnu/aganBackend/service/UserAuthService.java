package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.repository.UserRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import no.ntnu.aganBackend.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <h1>UserAuthService</h1>
 *
 * Description:
 *
 * <p>The UserAuthService class handles business logic for user registration and authentication.
 * It provides methods for creating, reading, updating, and deleting users.</p>
 *
 */

@Service
public class UserAuthService {

  private static final Logger logger = LoggerFactory.getLogger(UserAuthService.class);


  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Constructs a new UserAuthService with the specified repository and password encoder.
   *
   * @param userRepository the user repository for database access.
   * @param passwordEncoder the password encoder used for hashing passwords.
   */
  @Autowired
  public UserAuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Registers a new user if the email is not already in use.
   * The password is hashed before it is stored in the database.
   *
   * @param firstname the user's first name
   * @param lastname  the user's last name
   * @param username  the user's chosen username
   * @param password  the user's raw password
   * @param email     the user's email address
   * @throws IllegalArgumentException if the email is already in use.
   */
  @Transactional
  public void registerUser(String firstname, String lastname, String username, String password, String email) {
    existsByEmail(email);

    String hashedPassword = passwordEncoder.encode(password);

    User user = new User(null, firstname, lastname, username, hashedPassword, email, Role.USER);

    Long generatedId = userRepository.saveUser(user);

    if (generatedId == null) {
      logger.error("User registration failed for email: {}", password);
      throw new IllegalStateException("User registration failed");
    } else {
      user.setId(generatedId);
      logger.info("User registered successfully with id: {} for email: {}", generatedId, password);
    }

  }

  private void existsByEmail(String email) {
    if (userRepository.existsByEmail(email)) {
      logger.warn("Attempted registration with an email already in use: {}", email);
      throw new IllegalArgumentException("The email is already in use");
    }

  }


}

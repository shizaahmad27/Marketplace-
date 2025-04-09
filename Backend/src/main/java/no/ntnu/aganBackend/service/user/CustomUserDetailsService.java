package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;
/**
 * <h3>Custom User Details Service</h3>
 * <p>Service responsible for loading user-specific data for Spring Security authentication.</p>
 *
 * <p>This service implements Spring Security's UserDetailsService to load user details
 * from the application's user repository during the authentication process.</p>
 *
 * Responsibility: Retrieves user data, converts it to Spring Security's UserDetails format,
 * and adds appropriate authorities based on the user's role.
 *
 * @see User
 * @see UserRepository
 * @see UserAuthService
 * @see org.springframework.security.core.userdetails.UserDetailsService
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {
  /**
   * Logger for logging authentication-related messages and errors.
   */
  private static final Logger logger = LoggerFactory.getLogger(UserAuthService.class);

  /**
   * Repository for accessing and managing user data in the database.
   * Used to retrieve user information for authentication.
   */
  private final UserRepository userRepository;
  /**
   * Instantiates a new Custom user details service.
   *
   * @param userRepository the user repository
   */
  public CustomUserDetailsService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

    /**
     * Load user by username user details.
     *
     * @param email the email
     * @return the user details
     * @throws UsernameNotFoundException the username not found exception
     */

  @Override
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    try {
      User user = userRepository.findUserByEmail(email);
      GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().toString());

      return new org.springframework.security.core.userdetails.User(
              user.getEmail(),
              user.getPassword(),
              Collections.singletonList(authority)
      );
    } catch (UserNotFoundException e) {
      logger.error("User not found: " + email, e);
    }
    return null;
  }

}

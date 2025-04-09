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
 * The type Custom user details service.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {
  private static final Logger logger = LoggerFactory.getLogger(UserAuthService.class);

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

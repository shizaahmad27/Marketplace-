package no.ntnu.aganBackend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * <h3>Security Password Configuration</h3>
 *
 * Configures password encoding settings for the application.
 * Provides a BCrypt password encoder bean for securely hashing and verifying passwords.
 *
 * @see org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
 * @see org.springframework.context.annotation.Configuration
 */
@Configuration
public class SecurityPasswordConfig {

  /**
   * Creates and configures a password encoder for the application.
   * Uses BCrypt hashing algorithm for secure password storage and verification.
   *
   * @return the configured BCryptPasswordEncoder instance
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
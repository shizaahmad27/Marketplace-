package no.ntnu.aganBackend.security;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class SecurityPasswordConfigTest {

  @Test
  public void testPasswordEncoder() {
    SecurityPasswordConfig config = new SecurityPasswordConfig();
    PasswordEncoder encoder = config.passwordEncoder();
    assertNotNull(encoder);
    assertTrue(encoder instanceof BCryptPasswordEncoder);

    String rawPassword = "password123";
    String encoded = encoder.encode(rawPassword);
    assertNotEquals(rawPassword, encoded);
    assertTrue(encoder.matches(rawPassword, encoded));
  }
}

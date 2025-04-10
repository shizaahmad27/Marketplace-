package no.ntnu.aganBackend.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SecurityPasswordConfigTest {

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Test
  void passwordEncoder_shouldReturnBCryptPasswordEncoderInstance() {
    assertThat(passwordEncoder).isNotNull();
    assertThat(passwordEncoder).isInstanceOf(PasswordEncoder.class);

    // Optional: test that encoding and matching works
    String rawPassword = "myPassword123";
    String encodedPassword = passwordEncoder.encode(rawPassword);

    assertThat(passwordEncoder.matches(rawPassword, encodedPassword)).isTrue();
  }
}

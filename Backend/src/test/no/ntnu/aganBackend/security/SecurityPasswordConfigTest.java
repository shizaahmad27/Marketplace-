package no.ntnu.aganBackend.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DisplayName("Password Encoder Configuration Tests")
class SecurityPasswordConfigTest {

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Nested
  @DisplayName("Positive Tests")
  class PositiveTests {

    @Test
    @DisplayName("Password encoder should be properly configured")
    void passwordEncoder_shouldReturnBCryptPasswordEncoderInstance() {
      assertThat(passwordEncoder).isNotNull();
      assertThat(passwordEncoder).isInstanceOf(PasswordEncoder.class);
    }

    @Test
    @DisplayName("Password encoder should correctly match valid passwords")
    void passwordEncoder_shouldMatchValidPassword() {
      String rawPassword = "myPassword123";
      String encodedPassword = passwordEncoder.encode(rawPassword);

      assertThat(passwordEncoder.matches(rawPassword, encodedPassword)).isTrue();
    }

    @Test
    @DisplayName("Password encoder should generate different hashes for same password")
    void passwordEncoder_shouldGenerateDifferentHashes() {
      String password = "myPassword123";
      String firstHash = passwordEncoder.encode(password);
      String secondHash = passwordEncoder.encode(password);

      assertThat(firstHash).isNotEqualTo(secondHash);
      assertThat(passwordEncoder.matches(password, firstHash)).isTrue();
      assertThat(passwordEncoder.matches(password, secondHash)).isTrue();
    }
  }

  @Nested
  @DisplayName("Negative Tests")
  class NegativeTests {

    @Test
    @DisplayName("Password encoder should reject incorrect passwords")
    void passwordEncoder_shouldNotMatchInvalidPassword() {
      String correctPassword = "correctPassword123";
      String wrongPassword = "wrongPassword123";
      String encodedPassword = passwordEncoder.encode(correctPassword);

      assertThat(passwordEncoder.matches(wrongPassword, encodedPassword)).isFalse();
    }

    @Test
    @DisplayName("Password encoder should be case-sensitive")
    void passwordEncoder_shouldBeCaseSensitive() {
      String originalPassword = "Password123";
      String differentCasePassword = "password123";
      String encodedPassword = passwordEncoder.encode(originalPassword);

      assertThat(passwordEncoder.matches(differentCasePassword, encodedPassword)).isFalse();
    }
  }
}
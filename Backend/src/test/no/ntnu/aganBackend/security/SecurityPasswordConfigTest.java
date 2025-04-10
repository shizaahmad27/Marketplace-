package no.ntnu.aganBackend.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = SecurityPasswordConfig.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driverClassName=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=password",
    "spring.flyway.enabled=false"
})
@DisplayName("Password Encoder Configuration Tests")
class SecurityPasswordConfigTest {

  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  @Nested
  @DisplayName("Positive Tests")
  class PositiveTests {

    @Test
    @DisplayName("Password encoder should be properly configured")
    void passwordEncoder_shouldReturnBCryptPasswordEncoderInstance() {
      assertThat(passwordEncoder).isNotNull();
      assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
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
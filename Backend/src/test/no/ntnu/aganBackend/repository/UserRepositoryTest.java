package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.*;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

/**
 * The type User repository test.
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class UserRepositoryTest {

  @Autowired
  private UserRepository userRepository;

  private User testUser;

  /**
   * Sets up.
   */
  @BeforeEach
  void setUp() {
    testUser = new User(null, "Ola", "Nordmann", "ola123",
        "hash123", "ola@nordmann.com", Role.USER);
  }

  /**
   * Save user should return generated id.
   */
  @Test
  void saveUserShouldReturnGeneratedId() {
    Long generatedId = userRepository.saveUser(testUser);
    assertNotNull(generatedId, "Generated ID should not be null");
    assertTrue(generatedId > 0, "Generated ID should be positive");
  }

  /**
   * Find user by id should return user.
   */
  @Test
  void findUserByIdShouldReturnUser() {
    Long generatedId = userRepository.saveUser(testUser);
    User savedUser = userRepository.findUserById(generatedId);

    assertNotNull(savedUser, "Saved user should be retrievable");
    assertEquals(testUser.getFirstname(), savedUser.getFirstname());
    assertEquals(testUser.getLastname(), savedUser.getLastname());
    assertEquals(testUser.getUsername(), savedUser.getUsername());
    assertEquals(testUser.getEmail(), savedUser.getEmail());
    assertEquals(testUser.getPassword(), savedUser.getPassword());
    assertEquals(testUser.getRole(), savedUser.getRole());
  }

  /**
   * Find user by id should return null for non existent id.
   */
  @Test
  void findUserByIdShouldReturnNullForNonExistentId() {
    User user = userRepository.findUserById(999L);
    assertNull(user, "User should be null for non-existent ID");
  }

  /**
   * Find user by email should return user.
   */
  @Test
  void findUserByEmailShouldReturnUser() {
    Long generatedId = userRepository.saveUser(testUser);
    User user = userRepository.findUserByEmail(testUser.getEmail());

    assertNotNull(user, "User should be retrievable by email");
    assertEquals(testUser.getEmail(), user.getEmail());
    assertEquals(generatedId, user.getId());
  }

  /**
   * Find user by email should return null for non existent email.
   */
  @Test
  void findUserByEmailShouldReturnNullForNonExistentEmail() {
    User user = userRepository.findUserByEmail("nonexistent@example.com");
    assertNull(user, "User should be null for non-existent email");
  }

  /**
   * Exists by email should return true for existing email.
   */
  @Test
  void existsByEmailShouldReturnTrueForExistingEmail() {
    userRepository.saveUser(testUser);
    assertTrue(userRepository.existsByEmail(testUser.getEmail()),
        "existsByEmail should return true for existing email");
  }

  /**
   * Exists by email should return false for non existent email.
   */
  @Test
  void existsByEmailShouldReturnFalseForNonExistentEmail() {
    assertFalse(userRepository.existsByEmail("nonexistent@example.com"),
        "existsByEmail should return false for non-existent email");
  }
}
package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class UserRepositoryTest {

  private final UserRepository userRepository = new UserRepository();
  private final User testUser = new User(null, "Ola", "Nordmann", "ola123",
      "hash123", "ola@nordmann.com", Role.USER);


  UserRepositoryTest() {
  }

 @Test
  void saveUserShouldReturnGeneratedId() {
      Long generatedId = userRepository.saveUser(testUser);
      assertNotNull(generatedId, "Generated ID should not be null");
      assertTrue(generatedId > 0, "Generated ID should be positive");
  }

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

  @Test
  void findUserByIdShouldReturnNullForNonExistentId() {
      User user = userRepository.findUserById(999L);
      assertNull(user, "User should be null for non-existent ID");
  }

  @Test
  void findUserByUsernameShouldReturnUser() {
      userRepository.saveUser(testUser);
      User user = userRepository.findUserByUsername(testUser.getUsername());
      assertNotNull(user, "User should be retrievable by username");
      assertEquals(testUser.getUsername(), user.getUsername());
  }

  @Test
  void findUserByUsernameShouldReturnNullForNonExistentUsername() {
      User user = userRepository.findUserByUsername("nonexistent");
      assertNull(user, "User should be null for non-existent username");
  }

  @Test
  void findUserByEmailShouldReturnUser() {
      userRepository.saveUser(testUser);
      User user = userRepository.findUserByEmail(testUser.getEmail());
      assertNotNull(user, "User should be retrievable by email");
      assertEquals(testUser.getEmail(), user.getEmail());
  }

  @Test
  void findUserByEmailShouldReturnNullForNonExistentEmail() {
      User user = userRepository.findUserByEmail("nonexistent@example.com");
      assertNull(user, "User should be null for non-existent email");
  }

  @Test
  void existsByEmailShouldReturnTrueForExistingEmail() {
      userRepository.saveUser(testUser);
      assertTrue(userRepository.existsByEmail(testUser.getEmail()), "existsByEmail should return true for existing email");
  }

  @Test
  void existsByEmailShouldReturnFalseForNonExistentEmail() {
      assertFalse(userRepository.existsByEmail("nonexistent@example.com"), "existsByEmail should return false for non-existent email");
  }
}
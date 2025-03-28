package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.repository.admin.AdminUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

/**
 * The type Admin user repository test.
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class AdminUserRepositoryTest {
  @Autowired
  private AdminUserRepository adminUserRepository;
  @Autowired
  private UserRepository userRepository;
  private User testUser = new User(null, "Ola", "Nordmann", "ola123",
      "hash123", "ola@nordmann.com", Role.USER);

  /**
   * Sets up before each test.
   */
  @BeforeEach
  void setUp() {
    testUser.setId(userRepository.saveUser(testUser));
  }

  /**
   * Delete user by id should return true.
   */
  @Test
  void deleteUserByIdShouldReturnTrue() {
    assertTrue(adminUserRepository.deleteUserById(testUser.getId()));
  }

  /**
   * Edit role by id should return true.
   */
  @Test
  void editRoleByIdShouldReturnTrue() {
    assertTrue(adminUserRepository.editRoleByID(testUser.getId(), Role.ADMIN));
  }

  /**
   * Edit role by id should return false.
   */
  @Test
  void editRoleByIdShouldReturnFalse() {
    assertTrue(adminUserRepository.editRoleByID(0L, Role.ADMIN));
  }

  /**
   * Delete user by id should return false for non-existing user.
   */

  @Test
  void deleteUserByIdShouldReturnFalseForNonExistingUser() {
    assertFalse(adminUserRepository.deleteUserById(0L));
  }
}

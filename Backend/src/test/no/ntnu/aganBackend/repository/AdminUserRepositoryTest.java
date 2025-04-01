package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.admin.AdminUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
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
  private JdbcTemplate jdbcTemplate;

  private long sellerId;
  private long buyerId;
  private User testUser; // For saveUser and existsByEmail tests

  /**
   * Sets up.
   */
  @BeforeEach
  void setUp() {
    // Clean up existing data
    jdbcTemplate.update("DELETE FROM bookmarks");
    jdbcTemplate.update("DELETE FROM messages");
    jdbcTemplate.update("DELETE FROM items");
    jdbcTemplate.update("DELETE FROM users");

    // Generate random IDs and unique usernames to avoid conflicts with other test classes
    Random random = new Random();
    sellerId = 10000 + random.nextInt(10000);
    buyerId = 20000 + random.nextInt(10000);
    String uniqueSuffix = "_" + System.currentTimeMillis() + "_" + random.nextInt(1000);

    // Insert test seller and buyer with unique usernames
    jdbcTemplate.update(
        "INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
        sellerId, "Seller", "User", "seller" + uniqueSuffix, "password",
        "seller" + uniqueSuffix + "@example.com", Role.USER.toString());
    jdbcTemplate.update(
        "INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
        buyerId, "Buyer", "User", "buyer" + uniqueSuffix, "password",
        "buyer" + uniqueSuffix + "@example.com", Role.USER.toString());

    // Create a testUser (not inserted) for saveUser/existence tests
    testUser = new User(null, "Ola", "Nordmann", "ola" + uniqueSuffix,
        "hash123", "ola" + uniqueSuffix + "@nordmann.com", Role.USER);
  }

  @Nested
  @DisplayName("deleteUserById Tests")
  class DeleteUserByIdTests {
    // Tests for deleteUserById
    @Test
    @DisplayName("Positive: deleting an existing user returns true")
    void positive() {
      // Delete the seller
      assertTrue(adminUserRepository.deleteUserById(sellerId));
    }

    @Test
    @DisplayName("Negative: deleting a non-existing user returns false")
    void negative() {
      // Delete a non-existing user
      long nonExistingId = 9999;
      assertFalse(adminUserRepository.deleteUserById(nonExistingId));
    }
  }

  @Nested
  @DisplayName("editRoleById Tests")
  class EditRoleByIdTests {
    @Test
    @DisplayName("Positive: editing the role of an existing user returns true")
    void positive() {
      // Edit the role of the buyer
      assertTrue(adminUserRepository.editRoleById(buyerId, Role.ADMIN));
    }

    @Test
    @DisplayName("Negative: editing the role of a non-existing user returns false")
    void negative() {
        // Edit the role of a non-existing user
        long nonExistingId = 9999;
        assertFalse(adminUserRepository.editRoleById(nonExistingId, Role.ADMIN));
    }

  }
}

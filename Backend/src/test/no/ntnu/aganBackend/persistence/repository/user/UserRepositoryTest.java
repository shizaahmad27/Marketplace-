package no.ntnu.aganBackend.persistence.repository.user;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * The type User repository test.
 */
@SpringBootTest
@ActiveProfiles("test")
public class UserRepositoryTest {

  @Autowired
  private UserRepository userRepository;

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
  @DisplayName("saveUser Tests")
  class SaveUserTests {
    @Test
    @DisplayName("Positive: returns user for existing ID")
    void positive() {
      User user = userRepository.findUserById(sellerId);
      assertNotNull(user, "User should be found for sellerId");
      assertTrue(user.getUsername().startsWith("seller"),
              "Username should start with 'seller'");
    }
    @Test
    @DisplayName("Negative: database error returns null")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.update(any(org.springframework.jdbc.core.PreparedStatementCreator.class),
                any(org.springframework.jdbc.support.KeyHolder.class)))
                .thenThrow(new RuntimeException("DB error"));
        Long generatedId = userRepository.saveUser(testUser);
        assertNull(generatedId, "Expected null when DB error occurs");
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("findUserById Tests")
  class FindUserByIdTests {
    @Test
    @DisplayName("Positive: returns user for existing ID")
    void positive() {
      User user = userRepository.findUserById(sellerId);
      assertNotNull(user, "User should be found for sellerId");
      assertTrue(user.getUsername().startsWith("seller"),
              "Username should start with 'seller'");
    }

    @Test
    @DisplayName("Negative: non-existent ID returns null")
    void negative_nonExistent() {
      User user = userRepository.findUserById(999999L);
      assertNull(user, "Expected null for non-existent ID");
    }

    @Test
    @DisplayName("Negative: database error returns null")
    void negative_dbError() {
      // Since findUserById catches exceptions and returns null, we assert null.
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.queryForList(anyString(), anyLong()))
                .thenThrow(new RuntimeException("DB error"));
        User user = userRepository.findUserById(sellerId);
        assertNull(user, "Expected null when DB error occurs");
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("editUsernameById Tests")
  class EditUsernameTests {
    @Test
    @DisplayName("Positive: updates username successfully")
    void positive() {
      assertTrue(userRepository.editUsernameById(sellerId, "newSeller"));
      User user = userRepository.findUserById(sellerId);
      assertEquals("newSeller", user.getUsername());
    }

    @Test
    @DisplayName("Negative: database error returns false")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.update(anyString(), anyString(), anyLong()))
                .thenThrow(new RuntimeException("DB error"));
        assertFalse(userRepository.editUsernameById(sellerId, "failSeller"));
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("editPasswordById Tests")
  class EditPasswordTests {
    @Test
    @DisplayName("Positive: updates password successfully")
    void positive() {
      assertTrue(userRepository.editPasswordById(sellerId, "newPass"));
    }

    @Test
    @DisplayName("Negative: database error returns false")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.update(anyString(), anyString(), anyLong()))
                .thenThrow(new RuntimeException("DB error"));
        assertFalse(userRepository.editPasswordById(sellerId, "failPass"));
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("editEmailByID Tests")
  class EditEmailTests {
    @Test
    @DisplayName("Positive: updates email successfully")
    void positive() {
      assertTrue(userRepository.editEmailByID(sellerId, "newemail@example.com"));
      User user = userRepository.findUserById(sellerId);
      assertEquals("newemail@example.com", user.getEmail());
    }

    @Test
    @DisplayName("Negative: database error returns false")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.update(anyString(), anyString(), anyLong()))
                .thenThrow(new RuntimeException("DB error"));
        assertFalse(userRepository.editEmailByID(sellerId, "fail@example.com"));
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("editFirstnameByID Tests")
  class EditFirstnameTests {
    @Test
    @DisplayName("Positive: updates firstname successfully")
    void positive() {
      assertTrue(userRepository.editFirstnameByID(sellerId, "NewFirst"));
      User user = userRepository.findUserById(sellerId);
      assertEquals("NewFirst", user.getFirstname());
    }

    @Test
    @DisplayName("Negative: database error returns false")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.update(anyString(), anyString(), anyLong()))
                .thenThrow(new RuntimeException("DB error"));
        assertFalse(userRepository.editFirstnameByID(sellerId, "FailFirst"));
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("editLastNameByID Tests")
  class EditLastnameTests {
    @Test
    @DisplayName("Positive: updates lastname successfully")
    void positive() {
      assertTrue(userRepository.editLastNameByID(sellerId, "NewLast"));
      User user = userRepository.findUserById(sellerId);
      assertEquals("NewLast", user.getLastname());
    }

    @Test
    @DisplayName("Negative: database error returns false")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.update(anyString(), anyString(), anyLong()))
                .thenThrow(new RuntimeException("DB error"));
        assertFalse(userRepository.editLastNameByID(sellerId, "FailLast"));
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("editRoleByID Tests")
  class EditRoleTests {
    @Test
    @DisplayName("Positive: updates role successfully")
    void positive() {
      assertTrue(userRepository.editRoleByID(sellerId, Role.ADMIN));
      User user = userRepository.findUserById(sellerId);
      assertEquals(Role.ADMIN, user.getRole());
    }

    @Test
    @DisplayName("Negative: database error returns false")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        when(mockTpl.update(anyString(), anyString(), anyLong()))
                .thenThrow(new RuntimeException("DB error"));
        assertFalse(userRepository.editRoleByID(sellerId, Role.ADMIN));
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("findUserByEmail Tests")
  class FindUserByEmailTests {
    @Test
    @DisplayName("Positive: returns user for existing email")
    void positive() {
      Long id = userRepository.saveUser(testUser);
      User user = userRepository.findUserByEmail(testUser.getEmail());
      assertNotNull(user);
      assertEquals(testUser.getEmail(), user.getEmail());
      assertEquals(id, user.getId());
    }

    @Test
    @DisplayName("Negative: non-existent email returns null")
    void negative_nonExistent() {
      User user = userRepository.findUserByEmail("nonexistent@example.com");
      assertNull(user);
    }

    @Test
    @DisplayName("Negative: database error throws RuntimeException")
    void negative_dbError() {
      JdbcTemplate origTpl = (JdbcTemplate) ReflectionTestUtils.getField(userRepository, "template");
      JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
      try {
        ReflectionTestUtils.setField(userRepository, "template", mockTpl);
        // Use eq() for the email parameter to disambiguate.
        when(mockTpl.queryForList(anyString(), eq("fail@example.com")))
                .thenThrow(new DataAccessException("DB error") {});
        assertThrows(RuntimeException.class, () -> userRepository.findUserByEmail("fail@example.com"));
      } finally {
        ReflectionTestUtils.setField(userRepository, "template", origTpl);
      }
    }
  }

  @Nested
  @DisplayName("existsByEmail Tests")
  class ExistsByEmailTests {
    @Test
    @DisplayName("Positive: returns true for existing email")
    void positive() {
      userRepository.saveUser(testUser);
      assertTrue(userRepository.existsByEmail(testUser.getEmail()));
    }

    @Test
    @DisplayName("Negative: returns false for non-existent email")
    void negative() {
      assertFalse(userRepository.existsByEmail("nonexistent@example.com"));
    }
  }

  @Nested
  @DisplayName("returnUserByList Tests")
  class ReturnUserByListTests {
    @Test
    @DisplayName("Positive: maps list to User correctly")
    void positive() {
      Map<String, Object> map = new HashMap<>();
      map.put("id", 50000L);
      map.put("firstname", "Mapped");
      map.put("lastname", "User");
      map.put("username", "mappeduser");
      map.put("password", "hashed");
      map.put("email", "mapped@example.com");
      map.put("role", Role.USER.toString());
      List<Map<String, Object>> list = List.of(map);

      User user =  ReflectionTestUtils.invokeMethod(userRepository, "returnUserByList", list);
      assertNotNull(user);
      assertEquals(50000L, user.getId());
      assertEquals("Mapped", user.getFirstname());
      assertEquals("User", user.getLastname());
      assertEquals("mappeduser", user.getUsername());
      assertEquals("hashed", user.getPassword());
      assertEquals("mapped@example.com", user.getEmail());
      assertEquals(Role.USER, user.getRole());
    }
  }
  }





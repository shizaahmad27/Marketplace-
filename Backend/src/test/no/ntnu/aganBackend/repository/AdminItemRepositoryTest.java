package no.ntnu.aganBackend.repository;

import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.Status;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.repository.admin.AdminItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class AdminItemRepositoryTest {
  @Autowired
  private AdminItemRepository adminItemRepository;

  @Autowired
  private ItemRepository itemRepository;
  @Autowired
  private JdbcTemplate jdbcTemplate;
  @Autowired
  private UserRepository userRepository;
  @Autowired
  private CategoryRepository categoryRepository;
  @Autowired
  private LocationRepository locationRepository;


  User testSeller;
  User testBuyer;
  Category testCategory;
  Location testLocation;
  Item testItem;

  @BeforeEach
  void setUp() {
    try {
      jdbcTemplate.update("DELETE FROM bookmarks");
      jdbcTemplate.update("DELETE FROM items");
      jdbcTemplate.update("DELETE FROM users");
      jdbcTemplate.update("DELETE FROM categories");
      jdbcTemplate.update("DELETE FROM location");
    } catch (Exception e) {
    }

    jdbcTemplate.update(
        "INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
        1L, "Seller", "User", "seller", "password", "seller@example.com", Role.USER.toString()
    );
    jdbcTemplate.update(
        "INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
        2L, "Buyer", "User", "buyer", "password", "buyer@example.com", Role.USER.toString()
    );

    jdbcTemplate.update(
        "INSERT INTO categories (id, name, description) VALUES (?, ?, ?)",
        1L, "Test Category", "Test Category Description"
    );

    // Insert test location
    jdbcTemplate.update(
        "INSERT INTO location (id, longitude, latitude) VALUES (?, ?, ?)",
        1L, 10.123456, 60.123456
    );

    // Insert test item
    jdbcTemplate.update(
        "INSERT INTO items (id, name, brief_description, full_description, price, status, category_id, location_id, seller_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
        1L, "Test Item", "Brief description", "Full description", 100.0,
        Status.AVAILABLE.toString(), 1L, 1L, 1L
    );

    // Create model objects for tests
    testSeller = userRepository.findUserById(1L);
    testBuyer = userRepository.findUserById(2L);
    testCategory = categoryRepository.findCategoryById(1L);
    testLocation = locationRepository.findLocationById(1L);

    testItem = new Item();
    testItem.setId(1L);
    testItem.setName("Test Item");
    testItem.setBriefDescription("Brief description");
    testItem.setFullDescription("Full description");
    testItem.setPrice(100.0);
    testItem.setStatus(Status.AVAILABLE);
    testItem.setCategory(testCategory);
    testItem.setLocation(testLocation);
    testItem.setSeller(testSeller);
  }

  @Test
  void deleteItemByIdReturnsTrue() {
    assert (adminItemRepository.deleteItemById(testItem.getId()));
  }
}


//    this.id = id;
//    this.name = name;
//    this.briefDescription = briefDescription;
//    this.fullDescription = fullDescription;
//    this.price = price;
//    this.category = category;
//    this.seller = seller;
//    this.location = location;
//    this.buyer = buyer;


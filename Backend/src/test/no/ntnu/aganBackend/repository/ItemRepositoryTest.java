package no.ntnu.aganBackend.repository;

import no.ntnu.aganBackend.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class ItemRepositoryTest {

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

    private User testSeller;
    private User testBuyer;
    private Category testCategory;
    private Location testLocation;
    private Item testItem;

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
                1L, "Test Item", "Brief description", "Full description", 100.0, Status.AVAILABLE.toString(), 1L, 1L, 1L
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
    void getAllItemsShouldReturnAllItems() {
        List<Item> items = itemRepository.getAllItems();

        assertNotNull(items);
        assertFalse(items.isEmpty());
        assertEquals(1, items.size());
        assertEquals("Test Item", items.getFirst().getName());
    }


    @Test
    void addItemShouldCreateNewItem() {
        // First verify testCategory, testLocation, and testSeller are not null
        assertNotNull(testCategory, "Test category is null");
        assertNotNull(testLocation, "Test location is null");
        assertNotNull(testSeller, "Test seller is null");

        // Create a new item - don't set ID, let the repository handle it
        Item newItem = new Item();
        newItem.setName("New Item");
        newItem.setBriefDescription("New brief description");
        newItem.setFullDescription("New full description");
        newItem.setPrice(200.0);
        newItem.setCategory(testCategory);
        newItem.setLocation(testLocation);
        newItem.setSeller(testSeller);

        // Add the item
        boolean result = itemRepository.addItem(newItem);

        // Verify
        assertTrue(result);

        // Check the item exists in DB
        List<Item> items = itemRepository.getAllItems();
        assertEquals(2, items.size());
        assertTrue(items.stream().anyMatch(item -> "New Item".equals(item.getName())));
    }

    @Test
    void updateItemShouldModifyExistingItem() {
        Item updatedItem = new Item();
        updatedItem.setId(1L);
        updatedItem.setName("Updated Item");
        updatedItem.setPrice(150.0);

        boolean result = itemRepository.updateItem(updatedItem);

        assertTrue(result);

        List<Item> items = itemRepository.getAllItems();
        Item foundItem = items.stream()
                .filter(item -> item.getId().equals(1L))
                .findFirst()
                .orElse(null);

        assertNotNull(foundItem);
        assertEquals("Updated Item", foundItem.getName());
        assertEquals(150.0, foundItem.getPrice());
        assertEquals("Brief description", foundItem.getBriefDescription());
    }

    @Test
    void deleteItemByIdShouldRemoveItem() {
        boolean result = itemRepository.deleteItemById(1L);

        assertTrue(result);

        // Check the item no longer exists
        List<Item> items = itemRepository.getAllItems();
        assertTrue(items.isEmpty());
    }

    @Test
    void reserveItemShouldUpdateStatusAndBuyerId() {
        // Reserve the item
        boolean result = itemRepository.reserveItem(1L, 2L);

        // Verify
        assertTrue(result);

        // Check the item is reserved
        List<Item> items = itemRepository.getItemsByStatus(Status.RESERVED);
        assertEquals(1, items.size());
        assertEquals(1L, items.getFirst().getId());
        assertEquals(2L, items.getFirst().getBuyer().getId());
    }

    @Test
    void markItemAsSoldShouldUpdateStatusAndBuyerId() {
        // Mark the item as sold
        boolean result = itemRepository.markItemAsSold(1L, 2L);

        // Verify
        assertTrue(result);

        // Check the item is sold
        List<Item> items = itemRepository.getItemsByStatus(Status.SOLD);
        assertEquals(1, items.size());
        assertEquals(1L, items.getFirst().getId());
        assertEquals(2L, items.getFirst().getBuyer().getId());
    }

    @Test
    void cancelReservationShouldResetStatusAndBuyer() {
        // First reserve the item
        itemRepository.reserveItem(1L, 2L);

        // Then cancel the reservation
        boolean result = itemRepository.cancelReservation(1L);

        // Verify
        assertTrue(result);

        // Check the item is available again
        List<Item> items = itemRepository.getItemsByStatus(Status.AVAILABLE);
        assertEquals(1, items.size());
        assertEquals(1L, items.getFirst().getId());
        assertNull(items.getFirst().getBuyer());
    }

    @Test
    void getItemsByStatusShouldReturnMatchingItems() {
        // Should find our test item which is AVAILABLE
        List<Item> availableItems = itemRepository.getItemsByStatus(Status.AVAILABLE);
        assertEquals(1, availableItems.size());

        // Should not find any SOLD items
        List<Item> soldItems = itemRepository.getItemsByStatus(Status.SOLD);
        assertTrue(soldItems.isEmpty());

        // Mark the item as sold and check again
        itemRepository.markItemAsSold(1L, 2L);

        // Should now find 1 SOLD item
        soldItems = itemRepository.getItemsByStatus(Status.SOLD);
        assertEquals(1, soldItems.size());

        // And no AVAILABLE items
        availableItems = itemRepository.getItemsByStatus(Status.AVAILABLE);
        assertTrue(availableItems.isEmpty());
    }
}
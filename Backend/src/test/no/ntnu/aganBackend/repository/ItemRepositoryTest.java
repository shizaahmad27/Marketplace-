package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import no.ntnu.aganBackend.model.*;
import no.ntnu.aganBackend.persistence.repository.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.LocationRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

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

    private long sellerId;
    private long buyerId;
    private long categoryId;
    private long locationId;
    private long itemId;

    @BeforeEach
    void setUp() {
            jdbcTemplate.update("DELETE FROM bookmarks");
            jdbcTemplate.update("DELETE FROM items");
            jdbcTemplate.update("DELETE FROM users");
            jdbcTemplate.update("DELETE FROM categories");
            jdbcTemplate.update("DELETE FROM location");


        // Generate random IDs to avoid conflicts with other test classes
        Random random = new Random();
        sellerId = 10000 + random.nextInt(10000);
        buyerId = 20000 + random.nextInt(10000);
        categoryId = 30000 + random.nextInt(10000);
        locationId = 40000 + random.nextInt(10000);
        itemId = 50000 + random.nextInt(10000);

        // Insert test users, category, and location
        jdbcTemplate.update("INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
                sellerId, "Seller", "User", "seller", "password", "seller@example.com", Role.USER.toString());
        jdbcTemplate.update("INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
                buyerId, "Buyer", "User", "buyer", "password", "buyer@example.com", Role.USER.toString());
        jdbcTemplate.update("INSERT INTO categories (id, name, description) VALUES (?, ?, ?)",
                categoryId, "Test Category", "Test Category Description");
        jdbcTemplate.update("INSERT INTO location (id, longitude, latitude) VALUES (?, ?, ?)",
                locationId, 10.123456, 60.123456);
        jdbcTemplate.update("INSERT INTO items (id, name, brief_description, full_description, price, status, category_id, location_id, seller_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                itemId, "Test Item", "Brief description", "Full description", 100.0, Status.AVAILABLE.toString(), categoryId, locationId, sellerId);

        // Create model objects for tests
        testSeller = userRepository.findUserById(sellerId);
        testBuyer = userRepository.findUserById(buyerId);
        testCategory = categoryRepository.findCategoryById(categoryId);
        testLocation = locationRepository.findLocationById(locationId);

        testItem = new Item();
        testItem.setId(itemId);
        testItem.setName("Test Item");
        testItem.setBriefDescription("Brief description");
        testItem.setFullDescription("Full description");
        testItem.setPrice(100.0);
        testItem.setStatus(Status.AVAILABLE);
        testItem.setCategory(testCategory);
        testItem.setLocation(testLocation);
        testItem.setSeller(testSeller);
    }

    @Nested
    @DisplayName("getAllItems Tests")
    class GetAllItemsTests {
        @Test
        @DisplayName("Positive: returns all items")
        void positive() {
            List<Item> items = itemRepository.getAllItems();
            assertNotNull(items);
            assertEquals(1, items.size());
        }

        @Test
        @DisplayName("Positive: defaults null status to AVAILABLE")
        void nullStatusDefaultsToAvailable() {
            long newId = itemId + 1;
            jdbcTemplate.update("INSERT INTO items (id, name, brief_description, full_description, price, category_id, location_id, seller_id) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    newId, "NoStatusItem", "Brief", "Full", 99.99, categoryId, locationId, sellerId);
            List<Item> items = itemRepository.getAllItems();
            Item noStatusItem = items.stream().filter(i -> i.getId() == newId).findFirst().orElse(null);
            assertNotNull(noStatusItem);
            assertEquals(Status.AVAILABLE, noStatusItem.getStatus());
        }
    }

    @Nested
    @DisplayName("addItem Tests")
    class AddItemTests {
        @Test
        @DisplayName("Positive: successfully adds an item")
        void positive() {
            Item newItem = new Item();
            newItem.setName("New Item");
            newItem.setBriefDescription("New Brief");
            newItem.setFullDescription("New Full");
            newItem.setPrice(200.0);
            newItem.setCategory(testCategory);
            newItem.setLocation(testLocation);
            newItem.setSeller(testSeller);

            assertTrue(itemRepository.addItem(newItem));
            List<Item> items = itemRepository.getAllItems();
            assertEquals(2, items.size());
        }

        @Test
        @DisplayName("Negative: database error returns false")
        void negative_dbError() {
            JdbcTemplate orig = (JdbcTemplate) ReflectionTestUtils.getField(itemRepository, "template");
            JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
            try {
                ReflectionTestUtils.setField(itemRepository, "template", mockTpl);
                when(mockTpl.queryForObject(anyString(), eq(Long.class))).thenThrow(new RuntimeException("DB error"));
                Item newItem = new Item();
                newItem.setName("Error Item");
                newItem.setPrice(50.0);
                assertFalse(itemRepository.addItem(newItem));
            } finally {
                ReflectionTestUtils.setField(itemRepository, "template", orig);
            }
        }
    }

    @Nested
    @DisplayName("updateItem Tests")
    class UpdateItemTests {
        @Test
        @DisplayName("Positive: updates item successfully")
        void positive() {
            Item update = new Item();
            update.setId(testItem.getId());
            update.setName("Updated Name");
            update.setPrice(150.0);
            assertTrue(itemRepository.updateItem(update));
            Item updated = itemRepository.getItemById(testItem.getId());
            assertEquals("Updated Name", updated.getName());
            assertEquals(150.0, updated.getPrice());
        }

        @Test
        @DisplayName("Negative: database error returns false")
        void negative_dbError() {
            JdbcTemplate orig = (JdbcTemplate) ReflectionTestUtils.getField(itemRepository, "template");
            JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
            try {
                ReflectionTestUtils.setField(itemRepository, "template", mockTpl);
                when(mockTpl.queryForMap(anyString(), anyLong())).thenThrow(new RuntimeException("DB error"));
                Item update = new Item();
                update.setId(testItem.getId());
                update.setName("No Update");
                assertFalse(itemRepository.updateItem(update));
            } finally {
                ReflectionTestUtils.setField(itemRepository, "template", orig);
            }
        }

        @Test
        @DisplayName("Negative: non-existent item returns false")
        void negative_nonExistent() {
            Item update = new Item();
            update.setId(999L);
            update.setName("Non-existent");
            assertFalse(itemRepository.updateItem(update));
        }
    }

    @Nested
    @DisplayName("deleteItemById Tests")
    class DeleteItemTests {
        @Test
        @DisplayName("Positive: deletes existing item")
        void positive() {
            assertTrue(itemRepository.deleteItemById(testItem.getId()));
            List<Item> items = itemRepository.getAllItems();
            assertTrue(items.isEmpty());
        }

        @Test
        @DisplayName("Negative: non-existent item returns false")
        void negative() {
            assertFalse(itemRepository.deleteItemById(999L));
        }
    }

    @Nested
    @DisplayName("reserveItem Tests")
    class ReserveItemTests {
        @Test
        @DisplayName("Positive: reserves available item")
        void positive() {
            assertTrue(itemRepository.reserveItem(testItem.getId(), testBuyer.getId()));
            List<Item> reserved = itemRepository.getItemsByStatus(Status.RESERVED);
            assertEquals(1, reserved.size());
            assertEquals(testBuyer.getId(), reserved.get(0).getBuyer().getId());
        }

        @Test
        @DisplayName("Negative: item not available returns false")
        void negative_notAvailable() {
            itemRepository.markItemAsSold(testItem.getId(), testBuyer.getId());
            assertFalse(itemRepository.reserveItem(testItem.getId(), testBuyer.getId() + 1));
        }

        @Test
        @DisplayName("Negative: database error returns false")
        void negative_dbError() {
            JdbcTemplate orig = (JdbcTemplate) ReflectionTestUtils.getField(itemRepository, "template");
            JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
            try {
                ReflectionTestUtils.setField(itemRepository, "template", mockTpl);
                when(mockTpl.update(anyString(), any(), anyLong(), anyString()))
                        .thenThrow(new RuntimeException("DB error"));
                assertFalse(itemRepository.reserveItem(testItem.getId(), testBuyer.getId()));
            } finally {
                ReflectionTestUtils.setField(itemRepository, "template", orig);
            }
        }
    }

    @Nested
    @DisplayName("markItemAsSold Tests")
    class MarkItemAsSoldTests {
        @Test
        @DisplayName("Positive: marks item as sold")
        void positive() {
            assertTrue(itemRepository.markItemAsSold(testItem.getId(), testBuyer.getId()));
            List<Item> sold = itemRepository.getItemsByStatus(Status.SOLD);
            assertEquals(1, sold.size());
            assertEquals(testBuyer.getId(), sold.get(0).getBuyer().getId());
        }

        @Test
        @DisplayName("Negative: non-existent item returns false")
        void negative_nonExistent() {
            assertFalse(itemRepository.markItemAsSold(999L, testBuyer.getId()));
        }

        @Test
        @DisplayName("Negative: database error returns false")
        void negative_dbError() {
            JdbcTemplate orig = (JdbcTemplate) ReflectionTestUtils.getField(itemRepository, "template");
            JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
            try {
                ReflectionTestUtils.setField(itemRepository, "template", mockTpl);
                when(mockTpl.update(anyString(), any(), anyLong(), anyString(), anyString()))
                        .thenThrow(new RuntimeException("DB error"));
                assertFalse(itemRepository.markItemAsSold(testItem.getId(), testBuyer.getId()));
            } finally {
                ReflectionTestUtils.setField(itemRepository, "template", orig);
            }
        }
    }

    @Nested
    @DisplayName("cancelReservation Tests")
    class CancelReservationTests {
        @Test
        @DisplayName("Positive: cancels reservation")
        void positive() {
            itemRepository.reserveItem(testItem.getId(), testBuyer.getId());
            assertTrue(itemRepository.cancelReservation(testItem.getId()));
            List<Item> available = itemRepository.getItemsByStatus(Status.AVAILABLE);
            assertEquals(1, available.size());
            assertNull(available.get(0).getBuyer());
        }

        @Test
        @DisplayName("Negative: not reserved returns false")
        void negative_notReserved() {
            assertFalse(itemRepository.cancelReservation(testItem.getId()));
        }

        @Test
        @DisplayName("Negative: database error returns false")
        void negative_dbError() {
            JdbcTemplate orig = (JdbcTemplate) ReflectionTestUtils.getField(itemRepository, "template");
            JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
            try {
                ReflectionTestUtils.setField(itemRepository, "template", mockTpl);
                when(mockTpl.update(anyString(), any(), anyLong(), anyString()))
                        .thenThrow(new RuntimeException("DB error"));
                assertFalse(itemRepository.cancelReservation(testItem.getId()));
            } finally {
                ReflectionTestUtils.setField(itemRepository, "template", orig);
            }
        }
    }

    @Nested
    @DisplayName("getItemsByStatus Tests")
    class GetItemsByStatusTests {
        @Test
        @DisplayName("Positive: returns items matching status")
        void positive() {
            List<Item> available = itemRepository.getItemsByStatus(Status.AVAILABLE);
            assertEquals(1, available.size());
            List<Item> sold = itemRepository.getItemsByStatus(Status.SOLD);
            assertTrue(sold.isEmpty());
        }
    }

    @Nested
    @DisplayName("getItemById Tests")
    class GetItemByIdTests {
        @Test
        @DisplayName("Positive: returns item when exists")
        void positive() {
            Item item = itemRepository.getItemById(testItem.getId());
            assertNotNull(item);
            assertEquals(testItem.getName(), item.getName());
        }

        @Test
        @DisplayName("Negative: non-existent item returns null")
        void negative_nonExistent() {
            assertNull(itemRepository.getItemById(999L));
        }

        @Test
        @DisplayName("Negative: database error returns null")
        void negative_dbError() {
            JdbcTemplate orig = (JdbcTemplate) ReflectionTestUtils.getField(itemRepository, "template");
            JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
            try {
                ReflectionTestUtils.setField(itemRepository, "template", mockTpl);
                when(mockTpl.queryForList(anyString(), anyLong()))
                        .thenThrow(new RuntimeException("DB error"));
                assertNull(itemRepository.getItemById(testItem.getId()));
            } finally {
                ReflectionTestUtils.setField(itemRepository, "template", orig);
            }
        }
    }

    @Nested
    @DisplayName("findItemsBySellerId Tests")
    class FindItemsBySellerIdTests {
        @Test
        @DisplayName("Positive: returns items for seller")
        void positive() {
            long secondItemId = testItem.getId() + 100;
            jdbcTemplate.update("INSERT INTO items (id, name, brief_description, full_description, price, status, category_id, location_id, seller_id) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    secondItemId, "Second Item", "Brief2", "Full2", 200.0, Status.AVAILABLE.toString(), categoryId, locationId, sellerId);
            List<Item> items = itemRepository.findItemsBySellerId(sellerId);
            assertEquals(2, items.size());
        }

        @Test
        @DisplayName("Negative: no items returns empty list")
        void negative_empty() {
            long newSellerId = 30000 + new Random().nextInt(10000);
            jdbcTemplate.update("INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    newSellerId, "NoItems", "User", "noitems", "password", "noitems@example.com", Role.USER.toString());
            List<Item> items = itemRepository.findItemsBySellerId(newSellerId);
            assertNotNull(items);
            assertTrue(items.isEmpty());
        }

        @Test
        @DisplayName("Negative: database error returns empty list")
        void negative_dbError() {
            JdbcTemplate orig = (JdbcTemplate) ReflectionTestUtils.getField(itemRepository, "template");
            JdbcTemplate mockTpl = Mockito.mock(JdbcTemplate.class);
            try {
                ReflectionTestUtils.setField(itemRepository, "template", mockTpl);
                when(mockTpl.queryForList(anyString(), anyLong()))
                        .thenThrow(new RuntimeException("DB error"));
                List<Item> items = itemRepository.findItemsBySellerId(sellerId);
                assertNotNull(items);
                assertTrue(items.isEmpty());
            } finally {
                ReflectionTestUtils.setField(itemRepository, "template", orig);
            }
        }
    }

    @Nested
    @DisplayName("returnItemByMap Tests")
    class ReturnItemByMapTests {
        @Test
        @DisplayName("Positive: maps all fields correctly")
        void positive_allFields() {
            Map<String, Object> map = new HashMap<>();
            map.put("id", 100L);
            map.put("name", "Mapped Item");
            map.put("brief_description", "Mapped Brief");
            map.put("full_description", "Mapped Full");
            map.put("price", 199.99);
            map.put("status", Status.RESERVED.toString());
            map.put("category_id", categoryId);
            map.put("location_id", locationId);
            map.put("seller_id", sellerId);
            map.put("buyer_id", buyerId);

            Item item = (Item) ReflectionTestUtils.invokeMethod(itemRepository, "returnItemByMap", map);
            assertNotNull(item);
            assertEquals(100L, item.getId());
            assertEquals("Mapped Item", item.getName());
            assertEquals("Mapped Brief", item.getBriefDescription());
            assertEquals("Mapped Full", item.getFullDescription());
            assertEquals(199.99, item.getPrice());
            assertEquals(Status.RESERVED, item.getStatus());
            assertEquals(categoryId, item.getCategory().getId());
            assertEquals(locationId, item.getLocation().getId());
            assertEquals(sellerId, item.getSeller().getId());
            assertEquals(buyerId, item.getBuyer().getId());
        }

        @Test
        @DisplayName("Positive: handles null buyer_id")
        void positive_nullBuyer() {
            Map<String, Object> map = new HashMap<>();
            map.put("id", 101L);
            map.put("name", "No Buyer Item");
            map.put("brief_description", "Mapped Brief");
            map.put("full_description", "Mapped Full");
            map.put("price", 150.0);
            map.put("status", Status.AVAILABLE.toString());
            map.put("category_id", categoryId);
            map.put("location_id", locationId);
            map.put("seller_id", sellerId);
            map.put("buyer_id", null);

            Item item = (Item) ReflectionTestUtils.invokeMethod(itemRepository, "returnItemByMap", map);
            assertNotNull(item);
            assertEquals(101L, item.getId());
            assertEquals("No Buyer Item", item.getName());
            assertEquals("Mapped Brief", item.getBriefDescription());
            assertEquals("Mapped Full", item.getFullDescription());
            assertEquals(150.0, item.getPrice());
            assertEquals(Status.AVAILABLE, item.getStatus());
            assertEquals(categoryId, item.getCategory().getId());
            assertEquals(locationId, item.getLocation().getId());
            assertEquals(sellerId, item.getSeller().getId());
            assertNull(item.getBuyer(), "Buyer should be null when buyer_id is null");
        }
    }
}

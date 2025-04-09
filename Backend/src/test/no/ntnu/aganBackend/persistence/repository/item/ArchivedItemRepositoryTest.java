package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.Status;
import no.ntnu.aganBackend.persistence.repository.ArchivedItemRepository;
import no.ntnu.aganBackend.persistence.repository.ItemRepository;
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

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class ArchivedItemRepositoryTest {

    @Autowired
    private ArchivedItemRepository archivedItemRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private long sellerId;
    private long buyerId;
    private long categoryId;
    private long locationId;
    private long itemId;

    private final String sellerUsername = "seller_archive_" + UUID.randomUUID().toString().substring(0, 8);
    private final String buyerUsername = "buyer_archive_" + UUID.randomUUID().toString().substring(0, 8);
    private final String sellerEmail = "seller_archive_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    private final String buyerEmail = "buyer_archive_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM archived_items");
        jdbcTemplate.update("DELETE FROM bookmarks");
        jdbcTemplate.update("DELETE FROM items");
        jdbcTemplate.update("DELETE FROM users");
        jdbcTemplate.update("DELETE FROM categories");
        jdbcTemplate.update("DELETE FROM location");

        Random random = new Random();
        sellerId = 10000 + random.nextInt(10000);
        buyerId = 20000 + random.nextInt(10000);
        categoryId = 30000 + random.nextInt(10000);
        locationId = 40000 + random.nextInt(10000);
        itemId = 50000 + random.nextInt(10000);

        jdbcTemplate.update("INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
                sellerId, "Seller", "User", sellerUsername, "password", sellerEmail, Role.USER.toString());
        jdbcTemplate.update("INSERT INTO users (id, firstname, lastname, username, password, email, role) VALUES (?, ?, ?, ?, ?, ?, ?)",
                buyerId, "Buyer", "User", buyerUsername, "password", buyerEmail, Role.USER.toString());
        jdbcTemplate.update("INSERT INTO categories (id, name, description) VALUES (?, ?, ?)",
                categoryId, "Test Category", "Test Category Description");
        jdbcTemplate.update("INSERT INTO location (id, longitude, latitude) VALUES (?, ?, ?)",
                locationId, 10.123456, 60.123456);
        jdbcTemplate.update("INSERT INTO items (id, name, brief_description, full_description, price, status, category_id, location_id, seller_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                itemId, "Test Item", "Brief description", "Full description", 100.0, Status.AVAILABLE.toString(), categoryId, locationId, sellerId);
    }

    @Nested
    @DisplayName("archiveItem Tests")
    class ArchiveItemTests {
        @Test
        @DisplayName("Positive: archives an item successfully")
        void positive() {
            assertTrue(archivedItemRepository.archiveItem(itemId));
            assertNull(itemRepository.getItemById(itemId), "Item should be removed from items table");
            List<Item> archivedItems = archivedItemRepository.getArchivedItemsBySellerId(sellerId);
            assertEquals(1, archivedItems.size(), "Item should be in archived items");
            assertEquals(itemId, archivedItems.getFirst().getId(), "Archived item should have same ID");
        }

        @Test
        @DisplayName("Negative: non-existent item returns false")
        void negative_nonExistent() {
            assertFalse(archivedItemRepository.archiveItem(999L));
        }

        @Test
        @DisplayName("Negative: exception during operation returns false")
        void negative_exception() {
            JdbcTemplate mockTemplate = Mockito.mock(JdbcTemplate.class);
            JdbcTemplate original = (JdbcTemplate) ReflectionTestUtils.getField(archivedItemRepository, "template");

            try {
                ReflectionTestUtils.setField(archivedItemRepository, "template", mockTemplate);
                when(mockTemplate.queryForObject(anyString(), eq(Integer.class), anyLong()))
                    .thenReturn(1); // Item exists
                when(mockTemplate.update(anyString(), anyLong()))
                    .thenThrow(new RuntimeException("Database error"));

                assertFalse(archivedItemRepository.archiveItem(itemId));
            } finally {
                ReflectionTestUtils.setField(archivedItemRepository, "template", original);
            }
        }
    }

    @Nested
    @DisplayName("unarchiveItem Tests")
    class UnarchiveItemTests {
        @Test
        @DisplayName("Positive: unarchives an item successfully")
        void positive() {
            archivedItemRepository.archiveItem(itemId);

            assertTrue(archivedItemRepository.unarchiveItem(itemId));
            assertNotNull(itemRepository.getItemById(itemId), "Item should be back in items table");
            List<Item> archivedItems = archivedItemRepository.getArchivedItemsBySellerId(sellerId);
            assertTrue(archivedItems.isEmpty(), "No items should be archived");
        }

        @Test
        @DisplayName("Negative: non-existent archived item returns false")
        void negative_nonExistent() {
            assertFalse(archivedItemRepository.unarchiveItem(999L));
        }

        @Test
        @DisplayName("Negative: exception during operation returns false")
        void negative_exception() {
            archivedItemRepository.archiveItem(itemId);

            JdbcTemplate mockTemplate = Mockito.mock(JdbcTemplate.class);
            JdbcTemplate original = (JdbcTemplate) ReflectionTestUtils.getField(archivedItemRepository, "template");

            try {
                ReflectionTestUtils.setField(archivedItemRepository, "template", mockTemplate);
                when(mockTemplate.queryForObject(anyString(), eq(Integer.class), anyLong()))
                    .thenReturn(1); // Item exists
                when(mockTemplate.update(anyString(), anyLong()))
                    .thenThrow(new RuntimeException("Database error"));

                assertFalse(archivedItemRepository.unarchiveItem(itemId));
            } finally {
                ReflectionTestUtils.setField(archivedItemRepository, "template", original);
            }
        }
    }

    @Nested
    @DisplayName("getArchivedItemsBySellerId Tests")
    class GetArchivedItemsBySellerIdTests {
        @Test
        @DisplayName("Positive: returns archived items for seller")
        void positive() {
            // Archive an item
            archivedItemRepository.archiveItem(itemId);

            List<Item> archivedItems = archivedItemRepository.getArchivedItemsBySellerId(sellerId);
            assertEquals(1, archivedItems.size());
            assertEquals(itemId, archivedItems.getFirst().getId());
        }

        @Test
        @DisplayName("Positive: returns empty list when no archived items")
        void positive_noItems() {
            List<Item> archivedItems = archivedItemRepository.getArchivedItemsBySellerId(sellerId);
            assertTrue(archivedItems.isEmpty());
        }

        @Test
        @DisplayName("Negative: exception returns empty list")
        void negative_exception() {
            JdbcTemplate mockTemplate = Mockito.mock(JdbcTemplate.class);
            JdbcTemplate original = (JdbcTemplate) ReflectionTestUtils.getField(archivedItemRepository, "template");

            try {
                ReflectionTestUtils.setField(archivedItemRepository, "template", mockTemplate);
                when(mockTemplate.queryForList(anyString(), anyLong()))
                    .thenThrow(new RuntimeException("Database error"));

                List<Item> items = archivedItemRepository.getArchivedItemsBySellerId(sellerId);
                assertTrue(items.isEmpty());
            } finally {
                ReflectionTestUtils.setField(archivedItemRepository, "template", original);
            }
        }
    }

    @Nested
    @DisplayName("getArchivedItemById Tests")
    class GetArchivedItemByIdTests {
        @Test
        @DisplayName("Positive: returns archived item by ID")
        void positive() {
            // Archive an item
            archivedItemRepository.archiveItem(itemId);

            Item item = archivedItemRepository.getArchivedItemById(itemId);
            assertNotNull(item);
            assertEquals(itemId, item.getId());
            assertEquals("Test Item", item.getName());
        }

        @Test
        @DisplayName("Negative: returns null for non-existent ID")
        void negative_nonExistent() {
            assertNull(archivedItemRepository.getArchivedItemById(999L));
        }

        @Test
        @DisplayName("Negative: exception returns null")
        void negative_exception() {
            // First archive the item
            archivedItemRepository.archiveItem(itemId);

            JdbcTemplate mockTemplate = Mockito.mock(JdbcTemplate.class);
            JdbcTemplate original = (JdbcTemplate) ReflectionTestUtils.getField(archivedItemRepository, "template");

            try {
                ReflectionTestUtils.setField(archivedItemRepository, "template", mockTemplate);
                when(mockTemplate.queryForList(anyString(), anyLong()))
                    .thenThrow(new RuntimeException("Database error"));

                assertNull(archivedItemRepository.getArchivedItemById(itemId));
            } finally {
                ReflectionTestUtils.setField(archivedItemRepository, "template", original);
            }
        }
    }

    @Nested
    @DisplayName("Helper Methods Tests")
    class HelperMethodsTests {
        @Test
        @DisplayName("itemExists: returns true when item exists")
        void itemExists_positive() {
            boolean result = Boolean.TRUE.equals(ReflectionTestUtils.invokeMethod(
                    archivedItemRepository,
                    "itemExists",
                    "items",
                    itemId
            ));
            assertTrue(result);
        }

        @Test
        @DisplayName("itemExists: returns false when item doesn't exist")
        void itemExists_negative() {
            boolean result = Boolean.TRUE.equals(ReflectionTestUtils.invokeMethod(
                    archivedItemRepository,
                    "itemExists",
                    "items",
                    999L
            ));
            assertFalse(result);
        }

        @Test
        @DisplayName("itemExists: handles exceptions properly")
        void itemExists_exception() {
            JdbcTemplate mockTemplate = Mockito.mock(JdbcTemplate.class);
            JdbcTemplate original = (JdbcTemplate) ReflectionTestUtils.getField(archivedItemRepository, "template");

            try {
                ReflectionTestUtils.setField(archivedItemRepository, "template", mockTemplate);
                when(mockTemplate.queryForObject(anyString(), eq(Integer.class), anyLong()))
                    .thenThrow(new RuntimeException("Database error"));

                boolean result = Boolean.TRUE.equals(ReflectionTestUtils.invokeMethod(
                        archivedItemRepository,
                        "itemExists",
                        "items",
                        itemId
                ));
                assertFalse(result);
            } finally {
                ReflectionTestUtils.setField(archivedItemRepository, "template", original);
            }
        }

        @Test
        @DisplayName("moveItem: successfully moves item between tables")
        void moveItem_positive() {
            Boolean itemExistsResult = ReflectionTestUtils.invokeMethod(
                    archivedItemRepository,
                    "itemExists",
                    "items",
                    itemId
            );
            assertNotNull(itemExistsResult);
            assertTrue(itemExistsResult, "Item should exist in items table before moving");

            ReflectionTestUtils.invokeMethod(
                archivedItemRepository,
                "moveItem",
                "items",
                "archived_items",
                itemId
            );

            Boolean itemStillExistsResult = ReflectionTestUtils.invokeMethod(
                    archivedItemRepository,
                    "itemExists",
                    "items",
                    itemId
            );
            assertNotNull(itemStillExistsResult);
            assertFalse(itemStillExistsResult, "Item should no longer exist in items table");

            Boolean archivedItemExistsResult = ReflectionTestUtils.invokeMethod(
                    archivedItemRepository,
                    "itemExists",
                    "archived_items",
                    itemId
            );
            assertNotNull(archivedItemExistsResult);
            assertTrue(archivedItemExistsResult, "Item should exist in archived_items table");
        }
        @Test
        @DisplayName("mapResultsToItems: correctly maps results to items")
        void mapResultsToItems_positive() {
            archivedItemRepository.archiveItem(itemId);

            List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT a.*, c.name as category_name, c.description as category_description, " +
                "l.longitude, l.latitude, " +
                "s.firstname as seller_firstname, s.lastname as seller_lastname, " +
                "s.username as seller_username, s.email as seller_email, s.role as seller_role, " +
                "b.id as buyer_id, b.firstname as buyer_firstname, b.lastname as buyer_lastname, " +
                "b.username as buyer_username, b.email as buyer_email, b.role as buyer_role " +
                "FROM archived_items a " +
                "LEFT JOIN categories c ON a.category_id = c.id " +
                "LEFT JOIN location l ON a.location_id = l.id " +
                "LEFT JOIN users s ON a.seller_id = s.id " +
                "LEFT JOIN users b ON a.buyer_id = b.id " +
                "WHERE a.id = ?",
                itemId
            );

            @SuppressWarnings("unchecked")
            List<Item> items = ReflectionTestUtils.invokeMethod(
                archivedItemRepository,
                "mapResultsToItems",
                results
            );

            assertNotNull(items);
            assertEquals(1, items.size());
            assertEquals(itemId, items.getFirst().getId());
            assertEquals("Test Item", items.getFirst().getName());
        }

        @Test
        @DisplayName("mapResultsToItems: handles empty results")
        void mapResultsToItems_empty() {
            List<Map<String, Object>> results = jdbcTemplate.queryForList(
                "SELECT a.*, c.name as category_name, c.description as category_description " +
                "FROM archived_items a " +
                "LEFT JOIN categories c ON a.category_id = c.id " +
                "WHERE a.id = ?",
                999L
            );

            @SuppressWarnings("unchecked")
            List<Item> items = ReflectionTestUtils.invokeMethod(
                archivedItemRepository,
                "mapResultsToItems",
                results
            );

            assertNotNull(items);
            assertTrue(items.isEmpty());
        }
    }
}
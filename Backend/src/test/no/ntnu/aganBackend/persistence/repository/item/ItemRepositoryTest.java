package no.ntnu.aganBackend.persistence.repository.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.item.Location;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@ExtendWith(MockitoExtension.class)
public class ItemRepositoryTest {

  @Mock
  private JdbcTemplate jdbcTemplate;

  @Mock
  private RowMapper<Item> itemRowMapper;

  @InjectMocks
  private ItemRepository itemRepository;

  private User testSeller;
  private User testBuyer;
  private Category testCategory;
  private Location testLocation;
  private Item testItem;

  private long sellerId = 10001;
  private long buyerId = 20001;
  private long categoryId = 30001;
  private long locationId = 40001;
  private long itemId = 50001;

  /**
   * Sets up.
   *
   * @throws RepositoryException the repository exception
   */
  @BeforeEach
  void setUp() throws RepositoryException {
    // Create model objects for tests
    testSeller = new User();
    testSeller.setId(sellerId);
    testSeller.setFirstname("Seller");
    testSeller.setLastname("User");
    testSeller.setUsername("seller");
    testSeller.setPassword("password");
    testSeller.setEmail("seller@example.com");
    testSeller.setRole(Role.USER);

    testBuyer = new User();
    testBuyer.setId(buyerId);
    testBuyer.setFirstname("Buyer");
    testBuyer.setLastname("User");
    testBuyer.setUsername("buyer");
    testBuyer.setPassword("password");
    testBuyer.setEmail("buyer@example.com");
    testBuyer.setRole(Role.USER);

    testCategory = new Category();
    testCategory.setId(categoryId);
    testCategory.setName("Test Category");
    testCategory.setDescription("Test Category Description");

    testLocation = new Location();
    testLocation.setId(locationId);
    testLocation.setLongitude(String.valueOf(10.123456));
    testLocation.setLatitude(String.valueOf(60.123456));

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
      // Create list of items to return
      List<Item> mockItems = new ArrayList<>();
      mockItems.add(testItem);

      // This is the key part - match the implementation details exactly
      // We need to manually capture the ResultSetExtractor and return our data
      lenient().when(jdbcTemplate.query(eq("SELECT * FROM items"), any(ResultSetExtractor.class)))
          .thenAnswer(invocation -> {
            return mockItems;
          });

      // Call the method under test
      List<Item> result = itemRepository.getAllItems();

      // Assertions
      assertNotNull(result);
      assertEquals(1, result.size());
      assertEquals(testItem.getName(), result.get(0).getName());
    }
  }

  /**
   * The type Get item by id tests.
   */
  @Nested
  @DisplayName("getItemById Tests")
  class GetItemByIdTests {
    /**
     * Positive.
     *
     * @throws NotFoundException the not found exception
     */
    @Test
    @DisplayName("Positive: returns item when exists")
    void positive() throws NotFoundException {
      when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), anyLong()))
          .thenReturn(testItem);

      Item item = itemRepository.getItemById(testItem.getId());

      assertNotNull(item);
      assertEquals(testItem.getName(), item.getName());
    }

    /**
     * Negative non existent.
     */
    @Test
    @DisplayName("Negative: throws NotFoundException for non-existent item")
    void negative_nonExistent() {
      when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), anyLong()))
          .thenThrow(new EmptyResultDataAccessException(1));

      assertThrows(NotFoundException.class, () -> {
        itemRepository.getItemById(999L);
      });
    }
  }

  @Nested
  @DisplayName("deleteItemAndChildRecords Tests")
  class DeleteItemAndChildRecordsTests {

    @Test
    @DisplayName("Positive: successfully deletes item and related records")
    void positive() {
      // Mock successful deletion of related records (bookmarks and images)
      when(jdbcTemplate.update(
          eq("DELETE FROM bookmarks WHERE item_id = ?"),
          eq(itemId))).thenReturn(2); // 2 bookmarks deleted

      when(jdbcTemplate.update(
          eq("DELETE FROM images WHERE item_id = ?"),
          eq(itemId))).thenReturn(3); // 3 images deleted

      // Mock successful deletion of the item
      when(jdbcTemplate.update(
          eq("DELETE FROM items WHERE id = ?"),
          eq(itemId))).thenReturn(1); // 1 item deleted

      boolean result = itemRepository.deleteItemAndChildRecords(itemId);

      assertTrue(result);
      verify(jdbcTemplate).update("DELETE FROM bookmarks WHERE item_id = ?", itemId);
      verify(jdbcTemplate).update("DELETE FROM images WHERE item_id = ?", itemId);
      verify(jdbcTemplate).update("DELETE FROM items WHERE id = ?", itemId);
    }

    @Test
    @DisplayName("Negative: returns false when item doesn't exist")
    void negative_itemNotFound() {
      // Mock successful deletion of related records but item not found
      when(jdbcTemplate.update(
          eq("DELETE FROM bookmarks WHERE item_id = ?"),
          eq(itemId))).thenReturn(0);

      when(jdbcTemplate.update(
          eq("DELETE FROM images WHERE item_id = ?"),
          eq(itemId))).thenReturn(0);

      when(jdbcTemplate.update(
          eq("DELETE FROM items WHERE id = ?"),
          eq(itemId))).thenReturn(0);

      boolean result = itemRepository.deleteItemAndChildRecords(itemId);

      assertFalse(result);
      verify(jdbcTemplate).update("DELETE FROM bookmarks WHERE item_id = ?", itemId);
      verify(jdbcTemplate).update("DELETE FROM images WHERE item_id = ?", itemId);
      verify(jdbcTemplate).update("DELETE FROM items WHERE id = ?", itemId);
    }

    @Test
    @DisplayName("Negative: handles database error gracefully")
    void negative_databaseError() {
      // Mock the database error using when()
      doThrow(new DataAccessException("Database error") {
      })
          .when(jdbcTemplate)
          .update(anyString(), anyLong());

      // Execute and verify
      assertThrows(DataAccessException.class, () -> {
        itemRepository.deleteItemAndChildRecords(itemId);
      });

      // Verify first delete attempt was made
      verify(jdbcTemplate).update(eq("DELETE FROM bookmarks WHERE item_id = ?"), eq(itemId));
    }
  }

  @Nested
  @DisplayName("updateItem Tests")
  class UpdateItemTests {

    @Test
    @DisplayName("Positive: successfully updates existing item")
    void positive() throws NotFoundException {
      // Mock existing item data
      Map<String, Object> existingData = new HashMap<>();
      existingData.put("name", "Old Name");
      existingData.put("brief_description", "Old Brief");
      existingData.put("detailed_description", "Old Full");
      existingData.put("price", 50.0);
      existingData.put("category_id", 1L);
      existingData.put("location_id", 1L);
      existingData.put("seller_id", 1L);
      existingData.put("buyer_id", null);

      // Mock database responses
      when(jdbcTemplate.queryForMap(anyString(), eq(itemId)))
          .thenReturn(existingData);

      when(jdbcTemplate.update(
          anyString(),
          eq(testItem.getName()),
          eq(testItem.getBriefDescription()),
          eq(testItem.getFullDescription()),
          eq(testItem.getPrice()),
          eq(testCategory.getId()),
          eq(testLocation.getId()),
          eq(testSeller.getId()),
          isNull(),
          eq(itemId)
      )).thenReturn(1);

      boolean result = itemRepository.updateItem(testItem);

      assertTrue(result);
      verify(jdbcTemplate).queryForMap(anyString(), eq(itemId));
      verify(jdbcTemplate).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Negative: handles database error during update")
    void negative_databaseError() throws NotFoundException {
      // Mock existing data retrieval
      Map<String, Object> existingData = new HashMap<>();
      existingData.put("name", "Old Name");
      existingData.put("brief_description", "Old Brief");
      existingData.put("detailed_description", "Old Full");
      existingData.put("price", 50.0);
      existingData.put("category_id", 1L);
      existingData.put("location_id", 1L);
      existingData.put("seller_id", 1L);
      existingData.put("buyer_id", null);

      when(jdbcTemplate.queryForMap(anyString(), eq(itemId)))
          .thenReturn(existingData);

      // Mock update error
      when(jdbcTemplate.update(anyString(), any(Object[].class)))
          .thenThrow(new DataAccessException("Database error") {
          });

      boolean result = itemRepository.updateItem(testItem);

      assertFalse(result);
      verify(jdbcTemplate).queryForMap(anyString(), eq(itemId));
      verify(jdbcTemplate).update(anyString(), any(Object[].class));
    }
  }

  @Nested
  @DisplayName("getExistingItemData Tests (via updateItem)")
  class GetExistingItemDataTests {

    @Test
    @DisplayName("Positive: successfully retrieves existing item data")
    void positive() throws NotFoundException {
      // Mock existing item data
      Map<String, Object> existingData = new HashMap<>();
      existingData.put("id", itemId);
      existingData.put("name", "Old Name");
      existingData.put("brief_description", "Old Brief");
      existingData.put("detailed_description", "Old Full");
      existingData.put("price", 50.0);
      existingData.put("category_id", 1L);
      existingData.put("location_id", 1L);
      existingData.put("seller_id", 1L);
      existingData.put("buyer_id", null);

      when(jdbcTemplate.queryForMap(
          eq("SELECT * FROM items WHERE id = ?"),
          eq(itemId)
      )).thenReturn(existingData);

      when(jdbcTemplate.update(anyString(), any(Object[].class)))
          .thenReturn(1);

      boolean result = itemRepository.updateItem(testItem);

      assertTrue(result);
      verify(jdbcTemplate).queryForMap(
          eq("SELECT * FROM items WHERE id = ?"),
          eq(itemId)
      );
    }

    @Test
    @DisplayName("Negative: throws NotFoundException when item doesn't exist")
    void negative_itemNotFound() {
      when(jdbcTemplate.queryForMap(
          eq("SELECT * FROM items WHERE id = ?"),
          eq(itemId)
      )).thenThrow(new EmptyResultDataAccessException(1));

      assertThrows(NotFoundException.class, () -> {
        itemRepository.updateItem(testItem);
      });

      verify(jdbcTemplate).queryForMap(
          eq("SELECT * FROM items WHERE id = ?"),
          eq(itemId)
      );
    }

    @Test
    @DisplayName("Negative: handles database error")
    void negative_databaseError() throws NotFoundException {
      when(jdbcTemplate.queryForMap(
          eq("SELECT * FROM items WHERE id = ?"),
          eq(itemId)
      )).thenThrow(new DataAccessException("Database error") {
      });

      boolean result = itemRepository.updateItem(testItem);

      assertFalse(result);
      verify(jdbcTemplate).queryForMap(
          eq("SELECT * FROM items WHERE id = ?"),
          eq(itemId)
      );
    }
  }

  @Nested
  @DisplayName("mergeItemData Tests (via updateItem)")
  class MergeItemDataTests {

    @Test
    @DisplayName("Positive: merges partial updates with existing data")
    void positive_partialUpdate() throws NotFoundException {
      // Mock existing item data
      Map<String, Object> existingData = new HashMap<>();
      existingData.put("name", "Old Name");
      existingData.put("brief_description", "Old Brief");
      existingData.put("detailed_description", "Old Full");
      existingData.put("price", 50.0);
      existingData.put("category_id", 1L);
      existingData.put("location_id", 1L);
      existingData.put("seller_id", 1L);
      existingData.put("buyer_id", null);

      when(jdbcTemplate.queryForMap(anyString(), eq(itemId)))
          .thenReturn(existingData);

      // Create test item with only some fields updated
      Item partialItem = new Item();
      partialItem.setId(itemId);
      partialItem.setName("New Name");
      partialItem.setPrice(75.0);

      when(jdbcTemplate.update(anyString(), any(Object[].class)))
          .thenReturn(1);

      boolean result = itemRepository.updateItem(partialItem);

      assertTrue(result);
      verify(jdbcTemplate).update(
          anyString(),
          eq("New Name"),           // Updated
          eq("Old Brief"),          // Kept old
          eq("Old Full"),           // Kept old
          eq(75.0),                 // Updated
          eq(1L),                   // Kept old
          eq(1L),                   // Kept old
          eq(1L),                   // Kept old
          isNull(),                 // Kept old
          eq(itemId)
      );
    }

    @Test
    @DisplayName("Positive: handles all null values in new item")
    void positive_allNullValues() throws NotFoundException {
      // Mock existing item data
      Map<String, Object> existingData = new HashMap<>();
      existingData.put("name", "Old Name");
      existingData.put("brief_description", "Old Brief");
      existingData.put("detailed_description", "Old Full");
      existingData.put("price", 50.0);
      existingData.put("category_id", 1L);
      existingData.put("location_id", 1L);
      existingData.put("seller_id", 1L);
      existingData.put("buyer_id", null);

      when(jdbcTemplate.queryForMap(anyString(), eq(itemId)))
          .thenReturn(existingData);

      // Create empty test item
      Item emptyItem = new Item();
      emptyItem.setId(itemId);

      when(jdbcTemplate.update(
          eq("UPDATE items SET name = ?, brief_description = ?, full_description = ?, price = ?, category_id = ?, location_id = ?, seller_id = ?, buyer_id = ? WHERE id = ?"),
          eq("Old Name"),
          eq("Old Brief"),
          eq("Old Full"),
          eq(0.0),  // Default value for Double when not set
          eq(1L),
          eq(1L),
          eq(1L),
          isNull(),
          eq(itemId)
      )).thenReturn(1);

      boolean result = itemRepository.updateItem(emptyItem);

      assertTrue(result);
      verify(jdbcTemplate).queryForMap(anyString(), eq(itemId));
      verify(jdbcTemplate).update(
          eq("UPDATE items SET name = ?, brief_description = ?, full_description = ?, price = ?, category_id = ?, location_id = ?, seller_id = ?, buyer_id = ? WHERE id = ?"),
          eq("Old Name"),
          eq("Old Brief"),
          eq("Old Full"),
          eq(0.0),  // Match the actual default value
          eq(1L),
          eq(1L),
          eq(1L),
          isNull(),
          eq(itemId)
      );
    }

    @Test
    @DisplayName("Positive: merges complete new data")
    void positive_completeUpdate() throws NotFoundException {
      // Mock existing item data
      Map<String, Object> existingData = new HashMap<>();
      existingData.put("name", "Old Name");
      existingData.put("brief_description", "Old Brief");
      existingData.put("detailed_description", "Old Full");
      existingData.put("price", 50.0);
      existingData.put("category_id", 1L);
      existingData.put("location_id", 1L);
      existingData.put("seller_id", 1L);
      existingData.put("buyer_id", null);

      when(jdbcTemplate.queryForMap(anyString(), eq(itemId)))
          .thenReturn(existingData);

      // Create complete test item
      Item newItem = new Item();
      newItem.setId(itemId);
      newItem.setName("New Name");
      newItem.setBriefDescription("New Brief");
      newItem.setFullDescription("New Full");
      newItem.setPrice(75.0);
      newItem.setCategory(testCategory);
      newItem.setLocation(testLocation);
      newItem.setSeller(testSeller);
      newItem.setBuyer(testBuyer);

      when(jdbcTemplate.update(anyString(), any(Object[].class)))
          .thenReturn(1);

      boolean result = itemRepository.updateItem(newItem);

      assertTrue(result);
      verify(jdbcTemplate).update(
          anyString(),
          eq("New Name"),
          eq("New Brief"),
          eq("New Full"),
          eq(75.0),
          eq(testCategory.getId()),
          eq(testLocation.getId()),
          eq(testSeller.getId()),
          eq(testBuyer.getId()),
          eq(itemId)
      );
    }
  }

  @Nested
  @DisplayName("addItem Tests")
  class AddItemTests {

    @Test
    @DisplayName("Positive: successfully adds new item")
    void positive() {
      // Setup test item with all required fields
      Item newItem = new Item();
      newItem.setName("Test Item");
      newItem.setBriefDescription("Brief");
      newItem.setFullDescription("Full");
      newItem.setPrice(100.0);
      newItem.setLocation(testLocation);
      newItem.setCategory(testCategory);
      newItem.setSeller(testSeller);
      newItem.setStatus(Status.AVAILABLE);
      newItem.setArchived(false);
      newItem.setArchivedDate(null);

      // Mock successful insert with generated key
      when(jdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            KeyHolder holder = invocation.getArgument(1);

            // Verify SQL parameters
            Connection mockConn = mock(Connection.class);
            PreparedStatement mockPs = mock(PreparedStatement.class);
            when(mockConn.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(mockPs);

            creator.createPreparedStatement(mockConn);

            verify(mockPs).setString(1, "Test Item");
            verify(mockPs).setString(2, "Brief");
            verify(mockPs).setString(3, "Full");
            verify(mockPs).setDouble(4, 100.0);
            verify(mockPs).setLong(5, testLocation.getId());
            verify(mockPs).setLong(6, testCategory.getId());
            verify(mockPs).setLong(7, testSeller.getId());
            verify(mockPs).setString(8, Status.AVAILABLE.toString());
            verify(mockPs).setBoolean(9, false);
            verify(mockPs).setTimestamp(10, null);

            // Set generated key
            Map<String, Object> keys = new HashMap<>();
            keys.put("id", 1L);
            ((GeneratedKeyHolder) holder).getKeyList().add(keys);
            return 1;
          });

      Long result = itemRepository.addItem(newItem);

      assertNotNull(result);
      assertEquals(1L, result);
      verify(jdbcTemplate).update(any(PreparedStatementCreator.class), any(KeyHolder.class));
    }
  }

  @Nested
  @DisplayName("markItemAsSold Tests")
  class MarkItemAsSoldTests {

    @Test
    @DisplayName("Positive: marks available item as sold")
    void positive_availableItem() {
      Long itemId = 1L;
      Long buyerId = 2L;

      when(jdbcTemplate.update(
          eq("UPDATE items SET status = ?, buyer_id = ? WHERE id = ? AND (status = ? OR status = ?)"),
          eq(Status.SOLD.toString()),
          eq(buyerId),
          eq(itemId),
          eq(Status.AVAILABLE.toString()),
          eq(Status.RESERVED.toString())
      )).thenReturn(1);

      boolean result = itemRepository.markItemAsSold(itemId, buyerId);

      assertTrue(result);
      verify(jdbcTemplate).update(
          eq("UPDATE items SET status = ?, buyer_id = ? WHERE id = ? AND (status = ? OR status = ?)"),
          eq(Status.SOLD.toString()),
          eq(buyerId),
          eq(itemId),
          eq(Status.AVAILABLE.toString()),
          eq(Status.RESERVED.toString())
      );
    }

    @Test
    @DisplayName("Negative: fails on database error")
    void negative_databaseError() {
      Long itemId = 1L;
      Long buyerId = 2L;

      when(jdbcTemplate.update(
          anyString(),
          anyString(),
          any(),
          any(),
          anyString(),
          anyString()
      )).thenThrow(new DataAccessException("Database error") {
      });

      boolean result = itemRepository.markItemAsSold(itemId, buyerId);

      assertFalse(result);
      verify(jdbcTemplate).update(anyString(), anyString(), any(), any(), anyString(), anyString());
    }

    @Test
    @DisplayName("Negative: no rows affected")
    void negative_noRowsAffected() {
      Long itemId = 1L;
      Long buyerId = 2L;

      when(jdbcTemplate.update(
          anyString(),
          anyString(),
          any(),
          any(),
          anyString(),
          anyString()
      )).thenReturn(0);

      boolean result = itemRepository.markItemAsSold(itemId, buyerId);

      assertFalse(result);
      verify(jdbcTemplate).update(anyString(), anyString(), any(), any(), anyString(), anyString());
    }
  }

  @Nested
  @DisplayName("getItemsByStatus Tests")
  class GetItemsByStatusTests {

    @Test
    @DisplayName("Positive: retrieves items with given status")
    void positive() {
      // Create test items
      Item item1 = new Item();
      item1.setId(1L);
      item1.setStatus(Status.AVAILABLE);

      Item item2 = new Item();
      item2.setId(2L);
      item2.setStatus(Status.AVAILABLE);

      List<Item> expectedItems = Arrays.asList(item1, item2);

      when(jdbcTemplate.query(
          anyString(),
          any(RowMapper.class),
          anyString()
      )).thenReturn(expectedItems);

      List<Item> result = itemRepository.getItemsByStatus(Status.AVAILABLE);

      assertNotNull(result);
      assertEquals(2, result.size());
      assertEquals(expectedItems, result);
      verify(jdbcTemplate).query(
          eq("SELECT * FROM items WHERE status = ?"),
          any(RowMapper.class),
          eq(Status.AVAILABLE.toString())
      );
    }

    @Test
    @DisplayName("Negative: handles database error")
    void negative_databaseError() {
      when(jdbcTemplate.query(
          anyString(),
          any(RowMapper.class),
          anyString()
      )).thenThrow(new DataAccessException("Database error") {
      });

      List<Item> result = itemRepository.getItemsByStatus(Status.AVAILABLE);

      assertTrue(result.isEmpty());
      verify(jdbcTemplate).query(
          eq("SELECT * FROM items WHERE status = ?"),
          any(RowMapper.class),
          eq(Status.AVAILABLE.toString())
      );
    }
  }
@Nested
@DisplayName("Item Search Tests")
class ItemSearchTests {

    @Test
    @DisplayName("Find items by description")
    void findItemsByDescription() {
        String searchTerm = "test";
        Map<String, Object> item = new HashMap<>();
        item.put("id", 1L);
        item.put("description", "test description");

        when(jdbcTemplate.queryForList(
            eq("SELECT * FROM items WHERE (full_description LIKE ? OR brief_description LIKE ?) " +
               "AND (archived = FALSE AND status = 'AVAILABLE')"),
            eq("%test%"),
            eq("%test%")
        )).thenReturn(Arrays.asList(item));

        List<Map<String, Object>> results = itemRepository.findItemsByDescriptionMatch(searchTerm);

        assertNotNull(results);
        assertEquals(1, results.size());
        verify(jdbcTemplate).queryForList(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Find items by name")
    void findItemsByName() {
        String searchTerm = "test";
        Map<String, Object> item = new HashMap<>();
        item.put("id", 1L);
        item.put("name", "test item");

        when(jdbcTemplate.queryForList(
            eq("SELECT * FROM items WHERE name LIKE ? " +
               "AND (archived = FALSE AND status = 'AVAILABLE')"),
            eq("%test%")
        )).thenReturn(Arrays.asList(item));

        List<Map<String, Object>> results = itemRepository.findItemsByNameMatch(searchTerm);

        assertNotNull(results);
        assertEquals(1, results.size());
        verify(jdbcTemplate).queryForList(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Find items by category")
    void findItemsByCategory() {
        String searchTerm = "test";
        Map<String, Object> item = new HashMap<>();
        item.put("id", 1L);
        item.put("category", "test category");

        when(jdbcTemplate.queryForList(
            eq("SELECT i.* FROM items i " +
               "JOIN categories c ON i.category_id = c.id " +
               "WHERE c.name LIKE ? AND (i.archived = FALSE AND i.status = 'AVAILABLE')"),
            eq("%test%")
        )).thenReturn(Arrays.asList(item));

        List<Map<String, Object>> results = itemRepository.findItemsByCategoryMatch(searchTerm);

        assertNotNull(results);
        assertEquals(1, results.size());
        verify(jdbcTemplate).queryForList(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Handle search error")
    void handleSearchError() {
        when(jdbcTemplate.queryForList(
            anyString(),
            any(Object[].class)
        )).thenThrow(new DataAccessException("Database error") {});

        List<Map<String, Object>> results = itemRepository.findItemsByNameMatch("test");

        assertTrue(results.isEmpty());
        verify(jdbcTemplate).queryForList(anyString(), any(Object[].class));
    }
}
}
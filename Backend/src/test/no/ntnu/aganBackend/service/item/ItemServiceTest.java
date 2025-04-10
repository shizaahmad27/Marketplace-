package no.ntnu.aganBackend.service.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.entity.content.Notification;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.item.Location;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.content.NotificationRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.item.LocationRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

  @Mock
  private ItemRepository itemRepository;

  @Mock
  private LocationRepository locationRepository;

  @Mock
  private CategoryRepository categoryRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private NotificationRepository notificationRepository;

  @Mock
  private ObjectMapper objectMapper;

  @InjectMocks
  private ItemService itemService;

  private Item testItem;
  private Location testLocation;
  private Category testCategory;
  private User testSeller;
  private User testBuyer;
  private final Long validItemId = 1L;
  private final Long validLocationId = 2L;
  private final Long validCategoryId = 3L;
  private final Long validSellerId = 4L;
  private final Long validBuyerId = 5L;

  @BeforeEach
  void setUp() {
    testLocation = new Location();
    testLocation.setId(validLocationId);
    testLocation.setLatitude(String.valueOf(10.0));
    testLocation.setLongitude(String.valueOf(20.0));

    testCategory = new Category();
    testCategory.setId(validCategoryId);
    testCategory.setName("Test Category");

    testSeller = new User();
    testSeller.setId(validSellerId);
    testSeller.setUsername("seller");

    testBuyer = new User();
    testBuyer.setId(validBuyerId);
    testBuyer.setUsername("buyer");

    testItem = new Item();
    testItem.setId(validItemId);
    testItem.setName("Test Item");
    testItem.setBriefDescription("Test Description");
    testItem.setFullDescription("Test Full Description");
    testItem.setPrice(100.0);
    testItem.setStatus(Status.AVAILABLE);
    testItem.setLocation(testLocation);
    testItem.setCategory(testCategory);
    testItem.setSeller(testSeller);
  }

  @Nested
  @DisplayName("GetAllItems Tests")
  class GetAllItemsTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetAllItems_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getAllItems()).thenReturn(expectedItems);

        List<Item> result = itemService.getAllItems();

        assertEquals(expectedItems, result);
        verify(itemRepository).getAllItems();
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Database Error")
      void testGetAllItems_DatabaseError() {
        when(itemRepository.getAllItems()).thenThrow(new DataAccessException("Database error") {});

        List<Item> result = itemService.getAllItems();

        assertTrue(result.isEmpty());
        verify(itemRepository).getAllItems();
      }
    }
  }

  @Nested
  @DisplayName("DeleteItem Tests")
  class DeleteItemTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testDeleteItem_Success() {
        when(itemRepository.deleteItemAndChildRecords(validItemId)).thenReturn(true);

        boolean result = itemService.deleteItem(validItemId);

        assertTrue(result);
        verify(itemRepository).deleteItemAndChildRecords(validItemId);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Failed")
      void testDeleteItem_Failed() {
        when(itemRepository.deleteItemAndChildRecords(validItemId)).thenReturn(false);

        boolean result = itemService.deleteItem(validItemId);

        assertFalse(result);
        verify(itemRepository).deleteItemAndChildRecords(validItemId);
      }

      @Test
      @DisplayName("Database Error")
      void testDeleteItem_DatabaseError() {
        when(itemRepository.deleteItemAndChildRecords(validItemId))
            .thenThrow(new DataAccessException("Database error") {});

        boolean result = itemService.deleteItem(validItemId);

        assertFalse(result);
        verify(itemRepository).deleteItemAndChildRecords(validItemId);
      }
    }
  }

  @Nested
  @DisplayName("BuyItem Tests")
  class BuyItemTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testBuyItem_Success() throws Exception {
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
        when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
        when(userRepository.findUserById(validBuyerId)).thenReturn(testBuyer);
        when(objectMapper.writeValueAsString(any())).thenReturn("{\"name\":\"Test Item\",\"itemId\":1}");
        when(itemRepository.buyItem(validItemId, validBuyerId)).thenReturn(true);

        Boolean result = itemService.buyItem(validItemId, validBuyerId);

        assertTrue(result);
        verify(itemRepository).getItemById(validItemId);
        verify(userRepository).findUserById(validSellerId);
        verify(userRepository).findUserById(validBuyerId);
        verify(notificationRepository, times(2)).save(any(Notification.class));
        verify(itemRepository).buyItem(validItemId, validBuyerId);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Item Not Found")
      void testBuyItem_ItemNotFound() throws Exception {
        when(itemRepository.getItemById(validItemId)).thenThrow(new NotFoundException("Item not found"));

        Boolean result = itemService.buyItem(validItemId, validBuyerId);

        assertFalse(result);
        verify(itemRepository).getItemById(validItemId);
        verify(notificationRepository, never()).save(any(Notification.class));
        verify(itemRepository, never()).buyItem(anyLong(), anyLong());
      }
    }
  }

  @Nested
  @DisplayName("UpdateItem Tests")
  class UpdateItemTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testUpdateItem_Success() throws NotFoundException {
        when(itemRepository.updateItem(testItem)).thenReturn(true);

        boolean result = itemService.updateItem(testItem);

        assertTrue(result);
        verify(itemRepository).updateItem(testItem);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Not Found")
      void testUpdateItem_NotFound() throws NotFoundException {
        when(itemRepository.updateItem(testItem)).thenThrow(new NotFoundException("Item not found"));

        boolean result = itemService.updateItem(testItem);

        assertFalse(result);
        verify(itemRepository).updateItem(testItem);
      }

      @Test
      @DisplayName("Database Error")
      void testUpdateItem_DatabaseError() throws NotFoundException {
        when(itemRepository.updateItem(testItem)).thenThrow(new DataAccessException("Database error") {});

        boolean result = itemService.updateItem(testItem);

        assertFalse(result);
        verify(itemRepository).updateItem(testItem);
      }
    }
  }

  @Nested
  @DisplayName("GetItemById Tests")
  class GetItemByIdTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetItemById_Success() throws NotFoundException {
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);

        Item result = itemService.getItemById(validItemId);

        assertEquals(testItem, result);
        verify(itemRepository).getItemById(validItemId);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Not Found")
      void testGetItemById_NotFound() throws NotFoundException {
        when(itemRepository.getItemById(validItemId)).thenThrow(new NotFoundException("Item not found"));

        Item result = itemService.getItemById(validItemId);

        assertNull(result);
        verify(itemRepository).getItemById(validItemId);
      }

      @Test
      @DisplayName("Database Error")
      void testGetItemById_DatabaseError() throws NotFoundException {
        when(itemRepository.getItemById(validItemId)).thenThrow(new DataAccessException("Database error") {});

        Item result = itemService.getItemById(validItemId);

        assertNull(result);
        verify(itemRepository).getItemById(validItemId);
      }
    }
  }

  @Nested
  @DisplayName("GetItemsBySellerId Tests")
  class GetItemsBySellerIdTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetItemsBySellerId_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId))).thenReturn(expectedItems);

        List<Item> result = itemService.getItemsBySellerId(validSellerId);

        assertEquals(expectedItems, result);
        verify(itemRepository).getItemsByQuery(contains("seller_id"), eq(validSellerId));
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Database Error")
      void testGetItemsBySellerId_DatabaseError() {
        when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
            .thenThrow(new DataAccessException("Database error") {});

        List<Item> result = itemService.getItemsBySellerId(validSellerId);

        assertTrue(result.isEmpty());
        verify(itemRepository).getItemsByQuery(contains("seller_id"), eq(validSellerId));
      }
    }
  }

  @Nested
  @DisplayName("GetItemsByCategoryId Tests")
  class GetItemsByCategoryIdTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetItemsByCategoryId_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getItemsByQuery(anyString(), eq(validCategoryId))).thenReturn(expectedItems);

        List<Item> result = itemService.getItemsByCategoryId(validCategoryId);

        assertEquals(expectedItems, result);
        verify(itemRepository).getItemsByQuery(contains("category_id"), eq(validCategoryId));
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Database Error")
      void testGetItemsByCategoryId_DatabaseError() {
        when(itemRepository.getItemsByQuery(anyString(), eq(validCategoryId)))
            .thenThrow(new DataAccessException("Database error") {});

        List<Item> result = itemService.getItemsByCategoryId(validCategoryId);

        assertTrue(result.isEmpty());
        verify(itemRepository).getItemsByQuery(contains("category_id"), eq(validCategoryId));
      }
    }
  }

  @Nested
  @DisplayName("GetItemsByLocationId Tests")
  class GetItemsByLocationIdTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetItemsByLocationId_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getItemsByQuery(anyString(), eq(validLocationId))).thenReturn(expectedItems);

        List<Item> result = itemService.getItemsByLocationId(validLocationId);

        assertEquals(expectedItems, result);
        verify(itemRepository).getItemsByQuery(contains("location_id"), eq(validLocationId));
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Database Error")
      void testGetItemsByLocationId_DatabaseError() {
        when(itemRepository.getItemsByQuery(anyString(), eq(validLocationId)))
            .thenThrow(new DataAccessException("Database error") {});

        List<Item> result = itemService.getItemsByLocationId(validLocationId);

        assertTrue(result.isEmpty());
        verify(itemRepository).getItemsByQuery(contains("location_id"), eq(validLocationId));
      }
    }
  }

  @Nested
  @DisplayName("SearchItemsByName Tests")
  class SearchItemsByNameTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testSearchItemsByName_Success() throws NotFoundException {
        String searchTerm = "Test";
        List<Map<String, Object>> searchResults = new ArrayList<>();
        Map<String, Object> result1 = new HashMap<>();
        result1.put("id", validItemId);
        searchResults.add(result1);

        when(itemRepository.findItemsByNameMatch(searchTerm)).thenReturn(searchResults);
        when(itemRepository.getItemById(validItemId)).thenReturn(testItem);

        List<Item> results = itemService.searchItemsByName(searchTerm);

        assertEquals(1, results.size());
        assertEquals(testItem, results.get(0));
        verify(itemRepository).findItemsByNameMatch(searchTerm);
        verify(itemRepository).getItemById(validItemId);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Database Error")
      void testSearchItemsByName_DatabaseError() {
        String searchTerm = "Test";
        when(itemRepository.findItemsByNameMatch(searchTerm))
            .thenThrow(new DataAccessException("Database error") {});

        List<Item> results = itemService.searchItemsByName(searchTerm);

        assertTrue(results.isEmpty());
        verify(itemRepository).findItemsByNameMatch(searchTerm);
      }
    }
  }

  @Nested
  @DisplayName("AddItem Tests")
  class AddItemTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testAddItem_Success() throws Exception {
        when(locationRepository.save(testLocation)).thenReturn(validLocationId);
        when(locationRepository.findLocationById(validLocationId)).thenReturn(testLocation);
        when(categoryRepository.findCategoryById(validCategoryId)).thenReturn(testCategory);
        when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
        when(itemRepository.addItem(testItem)).thenReturn(validItemId);

        Long result = itemService.addItem(testItem);

        assertEquals(validItemId, result);
        verify(locationRepository).save(testLocation);
        verify(locationRepository).findLocationById(validLocationId);
        verify(categoryRepository).findCategoryById(validCategoryId);
        verify(userRepository).findUserById(validSellerId);
        verify(itemRepository).addItem(testItem);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Database Error")
      void testAddItem_DatabaseError() throws Exception {
        when(locationRepository.save(testLocation)).thenThrow(new DataAccessException("Database error") {});

        Long result = itemService.addItem(testItem);

        assertNull(result);
        verify(locationRepository).save(testLocation);
      }
    }
  }

  @Nested
  @DisplayName("MarkItemAsSold Tests")
  class MarkItemAsSoldTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testMarkItemAsSold_Success() {
        when(itemRepository.markItemAsSold(validItemId, validBuyerId)).thenReturn(true);

        boolean result = itemService.markItemAsSold(validItemId, validBuyerId);

        assertTrue(result);
        verify(itemRepository).markItemAsSold(validItemId, validBuyerId);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Failed")
      void testMarkItemAsSold_Failed() {
        when(itemRepository.markItemAsSold(validItemId, validBuyerId)).thenReturn(false);

        boolean result = itemService.markItemAsSold(validItemId, validBuyerId);

        assertFalse(result);
        verify(itemRepository).markItemAsSold(validItemId, validBuyerId);
      }

      @Test
      @DisplayName("Database Error")
      void testMarkItemAsSold_DatabaseError() {
        when(itemRepository.markItemAsSold(validItemId, validBuyerId))
            .thenThrow(new DataAccessException("Database error") {});

        boolean result = itemService.markItemAsSold(validItemId, validBuyerId);

        assertFalse(result);
        verify(itemRepository).markItemAsSold(validItemId, validBuyerId);
      }
    }
  }

  @Nested
  @DisplayName("GetReservedItems Tests")
  class GetReservedItemsTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetReservedItems_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getItemsByStatus(Status.RESERVED)).thenReturn(expectedItems);

        List<Item> result = itemService.getReservedItems();

        assertEquals(expectedItems, result);
        verify(itemRepository).getItemsByStatus(Status.RESERVED);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Exception")
      void testGetReservedItems_Exception() {
        when(itemRepository.getItemsByStatus(Status.RESERVED))
            .thenThrow(new RuntimeException("Unexpected error"));

        List<Item> result = itemService.getReservedItems();

        assertTrue(result.isEmpty());
        verify(itemRepository).getItemsByStatus(Status.RESERVED);
      }
    }
  }

  @Nested
  @DisplayName("GetItemsByStatus Tests")
  class GetItemsByStatusTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetItemsByStatus_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getItemsByStatus(Status.AVAILABLE)).thenReturn(expectedItems);

        List<Item> result = itemService.getItemsByStatus(Status.AVAILABLE);

        assertEquals(expectedItems, result);
        verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Database Error")
      void testGetItemsByStatus_DatabaseError() {
        when(itemRepository.getItemsByStatus(Status.AVAILABLE))
            .thenThrow(new DataAccessException("Database error") {});

        List<Item> result = itemService.getItemsByStatus(Status.AVAILABLE);

        assertTrue(result.isEmpty());
        verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
      }
    }
  }

  @Nested
  @DisplayName("GetAvailableItems Tests")
  class GetAvailableItemsTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetAvailableItems_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getItemsByStatus(Status.AVAILABLE)).thenReturn(expectedItems);

        List<Item> result = itemService.getAvailableItems();

        assertEquals(expectedItems, result);
        verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Exception")
      void testGetAvailableItems_Exception() {
        when(itemRepository.getItemsByStatus(Status.AVAILABLE))
            .thenThrow(new RuntimeException("Unexpected error"));

        List<Item> result = itemService.getAvailableItems();

        assertTrue(result.isEmpty());
        verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
      }
    }
  }

  @Nested
  @DisplayName("GetSoldItems Tests")
  class GetSoldItemsTests {
    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success")
      void testGetSoldItems_Success() {
        List<Item> expectedItems = new ArrayList<>();
        expectedItems.add(testItem);

        when(itemRepository.getItemsByStatus(Status.SOLD)).thenReturn(expectedItems);

        List<Item> result = itemService.getSoldItems();

        assertEquals(expectedItems, result);
        verify(itemRepository).getItemsByStatus(Status.SOLD);
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("Exception")
      void testGetSoldItems_Exception() {
        when(itemRepository.getItemsByStatus(Status.SOLD))
            .thenThrow(new RuntimeException("Unexpected error"));

        List<Item> result = itemService.getSoldItems();

        assertTrue(result.isEmpty());
        verify(itemRepository).getItemsByStatus(Status.SOLD);
      }
    }
  }
}
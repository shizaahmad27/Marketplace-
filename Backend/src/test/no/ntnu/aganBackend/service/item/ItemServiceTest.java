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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.test.util.ReflectionTestUtils;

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
    // Setup test objects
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

  @Test
  void testGetAllItems_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getAllItems()).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getAllItems();

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getAllItems();
  }

  @Test
  void testGetAllItems_DatabaseError() {
    // Arrange
    when(itemRepository.getAllItems()).thenThrow(new DataAccessException("Database error") {});

    // Act
    List<Item> result = itemService.getAllItems();

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getAllItems();
  }

  @Test
  void testDeleteItem_Success() {
    // Arrange
    when(itemRepository.deleteItemAndChildRecords(validItemId)).thenReturn(true);

    // Act
    boolean result = itemService.deleteItem(validItemId);

    // Assert
    assertTrue(result);
    verify(itemRepository).deleteItemAndChildRecords(validItemId);
  }

  @Test
  void testDeleteItem_Failed() {
    // Arrange
    when(itemRepository.deleteItemAndChildRecords(validItemId)).thenReturn(false);

    // Act
    boolean result = itemService.deleteItem(validItemId);

    // Assert
    assertFalse(result);
    verify(itemRepository).deleteItemAndChildRecords(validItemId);
  }

  @Test
  void testDeleteItem_DatabaseError() {
    // Arrange
    when(itemRepository.deleteItemAndChildRecords(validItemId))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    boolean result = itemService.deleteItem(validItemId);

    // Assert
    assertFalse(result);
    verify(itemRepository).deleteItemAndChildRecords(validItemId);
  }

  @Test
  void testBuyItem_Success() throws Exception {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(userRepository.findUserById(validBuyerId)).thenReturn(testBuyer);
    when(objectMapper.writeValueAsString(any())).thenReturn("{\"name\":\"Test Item\",\"itemId\":1}");
    when(itemRepository.buyItem(validItemId, validBuyerId)).thenReturn(true);

    // Act
    Boolean result = itemService.buyItem(validItemId, validBuyerId);

    // Assert
    assertTrue(result);
    verify(itemRepository).getItemById(validItemId);
    verify(userRepository).findUserById(validSellerId);
    verify(userRepository).findUserById(validBuyerId);
    verify(notificationRepository, times(2)).save(any(Notification.class));
    verify(itemRepository).buyItem(validItemId, validBuyerId);
  }

  @Test
  void testBuyItem_ItemNotFound() throws Exception {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenThrow(new NotFoundException("Item not found"));

    // Act
    Boolean result = itemService.buyItem(validItemId, validBuyerId);

    // Assert
    assertFalse(result);
    verify(itemRepository).getItemById(validItemId);
    verify(notificationRepository, never()).save(any(Notification.class));
    verify(itemRepository, never()).buyItem(anyLong(), anyLong());
  }

  @Test
  void testUpdateItem_Success() throws NotFoundException {
    // Arrange
    when(itemRepository.updateItem(testItem)).thenReturn(true);

    // Act
    boolean result = itemService.updateItem(testItem);

    // Assert
    assertTrue(result);
    verify(itemRepository).updateItem(testItem);
  }

  @Test
  void testUpdateItem_NotFound() throws NotFoundException {
    // Arrange
    when(itemRepository.updateItem(testItem)).thenThrow(new NotFoundException("Item not found"));

    // Act
    boolean result = itemService.updateItem(testItem);

    // Assert
    assertFalse(result);
    verify(itemRepository).updateItem(testItem);
  }

  @Test
  void testUpdateItem_DatabaseError() throws NotFoundException {
    // Arrange
    when(itemRepository.updateItem(testItem)).thenThrow(new DataAccessException("Database error") {});

    // Act
    boolean result = itemService.updateItem(testItem);

    // Assert
    assertFalse(result);
    verify(itemRepository).updateItem(testItem);
  }

  @Test
  void testGetItemById_Success() throws NotFoundException {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);

    // Act
    Item result = itemService.getItemById(validItemId);

    // Assert
    assertEquals(testItem, result);
    verify(itemRepository).getItemById(validItemId);
  }

  @Test
  void testGetItemById_NotFound() throws NotFoundException {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenThrow(new NotFoundException("Item not found"));

    // Act
    Item result = itemService.getItemById(validItemId);

    // Assert
    assertNull(result);
    verify(itemRepository).getItemById(validItemId);
  }

  @Test
  void testGetItemById_DatabaseError() throws NotFoundException {
    // Arrange
    when(itemRepository.getItemById(validItemId)).thenThrow(new DataAccessException("Database error") {});

    // Act
    Item result = itemService.getItemById(validItemId);

    // Assert
    assertNull(result);
    verify(itemRepository).getItemById(validItemId);
  }

  @Test
  void testGetItemsBySellerId_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId))).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getItemsBySellerId(validSellerId);

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByQuery(contains("seller_id"), eq(validSellerId));
  }

  @Test
  void testGetItemsBySellerId_DatabaseError() {
    // Arrange
    when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    List<Item> result = itemService.getItemsBySellerId(validSellerId);

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getItemsByQuery(contains("seller_id"), eq(validSellerId));
  }

  @Test
  void testGetItemsByCategoryId_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByQuery(anyString(), eq(validCategoryId))).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getItemsByCategoryId(validCategoryId);

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByQuery(contains("category_id"), eq(validCategoryId));
  }

  @Test
  void testGetItemsByCategoryId_DatabaseError() {
    // Arrange
    when(itemRepository.getItemsByQuery(anyString(), eq(validCategoryId)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    List<Item> result = itemService.getItemsByCategoryId(validCategoryId);

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getItemsByQuery(contains("category_id"), eq(validCategoryId));
  }

  @Test
  void testGetItemsByLocationId_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByQuery(anyString(), eq(validLocationId))).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getItemsByLocationId(validLocationId);

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByQuery(contains("location_id"), eq(validLocationId));
  }

  @Test
  void testGetItemsByLocationId_DatabaseError() {
    // Arrange
    when(itemRepository.getItemsByQuery(anyString(), eq(validLocationId)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    List<Item> result = itemService.getItemsByLocationId(validLocationId);

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getItemsByQuery(contains("location_id"), eq(validLocationId));
  }

  @Test
  void testSearchItemsByName_Success() throws NotFoundException {
    // Arrange
    String searchTerm = "Test";
    List<Map<String, Object>> searchResults = new ArrayList<>();
    Map<String, Object> result1 = new HashMap<>();
    result1.put("id", validItemId);
    searchResults.add(result1);

    when(itemRepository.findItemsByNameMatch(searchTerm)).thenReturn(searchResults);
    when(itemRepository.getItemById(validItemId)).thenReturn(testItem);

    // Act
    List<Item> results = itemService.searchItemsByName(searchTerm);

    // Assert
    assertEquals(1, results.size());
    assertEquals(testItem, results.get(0));
    verify(itemRepository).findItemsByNameMatch(searchTerm);
    verify(itemRepository).getItemById(validItemId);
  }

  @Test
  void testSearchItemsByName_DatabaseError() {
    // Arrange
    String searchTerm = "Test";
    when(itemRepository.findItemsByNameMatch(searchTerm))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    List<Item> results = itemService.searchItemsByName(searchTerm);

    // Assert
    assertTrue(results.isEmpty());
    verify(itemRepository).findItemsByNameMatch(searchTerm);
  }

  @Test
  void testAddItem_Success() throws Exception {
    // Arrange
    when(locationRepository.save(testLocation)).thenReturn(validLocationId);
    when(locationRepository.findLocationById(validLocationId)).thenReturn(testLocation);
    when(categoryRepository.findCategoryById(validCategoryId)).thenReturn(testCategory);
    when(userRepository.findUserById(validSellerId)).thenReturn(testSeller);
    when(itemRepository.addItem(testItem)).thenReturn(validItemId);

    // Act
    Long result = itemService.addItem(testItem);

    // Assert
    assertEquals(validItemId, result);
    verify(locationRepository).save(testLocation);
    verify(locationRepository).findLocationById(validLocationId);
    verify(categoryRepository).findCategoryById(validCategoryId);
    verify(userRepository).findUserById(validSellerId);
    verify(itemRepository).addItem(testItem);
  }

  @Test
  void testAddItem_DatabaseError() throws Exception {
    // Arrange
    when(locationRepository.save(testLocation)).thenThrow(new DataAccessException("Database error") {});

    // Act
    Long result = itemService.addItem(testItem);

    // Assert
    assertNull(result);
    verify(locationRepository).save(testLocation);
  }

  @Test
  void testMarkItemAsSold_Success() {
    // Arrange
    when(itemRepository.markItemAsSold(validItemId, validBuyerId)).thenReturn(true);

    // Act
    boolean result = itemService.markItemAsSold(validItemId, validBuyerId);

    // Assert
    assertTrue(result);
    verify(itemRepository).markItemAsSold(validItemId, validBuyerId);
  }

  @Test
  void testMarkItemAsSold_Failed() {
    // Arrange
    when(itemRepository.markItemAsSold(validItemId, validBuyerId)).thenReturn(false);

    // Act
    boolean result = itemService.markItemAsSold(validItemId, validBuyerId);

    // Assert
    assertFalse(result);
    verify(itemRepository).markItemAsSold(validItemId, validBuyerId);
  }

  @Test
  void testMarkItemAsSold_DatabaseError() {
    // Arrange
    when(itemRepository.markItemAsSold(validItemId, validBuyerId))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    boolean result = itemService.markItemAsSold(validItemId, validBuyerId);

    // Assert
    assertFalse(result);
    verify(itemRepository).markItemAsSold(validItemId, validBuyerId);
  }

  @Test
  void testGetReservedItems_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByStatus(Status.RESERVED)).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getReservedItems();

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByStatus(Status.RESERVED);
  }

  @Test
  void testGetReservedItems_Exception() {
    // Arrange
    when(itemRepository.getItemsByStatus(Status.RESERVED))
        .thenThrow(new RuntimeException("Unexpected error"));

    // Act
    List<Item> result = itemService.getReservedItems();

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getItemsByStatus(Status.RESERVED);
  }

  @Test
  void testGetItemsByStatus_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByStatus(Status.AVAILABLE)).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getItemsByStatus(Status.AVAILABLE);

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
  }

  @Test
  void testGetItemsByStatus_DatabaseError() {
    // Arrange
    when(itemRepository.getItemsByStatus(Status.AVAILABLE))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    List<Item> result = itemService.getItemsByStatus(Status.AVAILABLE);

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
  }

  @Test
  void testGetAvailableItems_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByStatus(Status.AVAILABLE)).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getAvailableItems();

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
  }

  @Test
  void testGetAvailableItems_Exception() {
    // Arrange
    when(itemRepository.getItemsByStatus(Status.AVAILABLE))
        .thenThrow(new RuntimeException("Unexpected error"));

    // Act
    List<Item> result = itemService.getAvailableItems();

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getItemsByStatus(Status.AVAILABLE);
  }

  @Test
  void testGetSoldItems_Success() {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByStatus(Status.SOLD)).thenReturn(expectedItems);

    // Act
    List<Item> result = itemService.getSoldItems();

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByStatus(Status.SOLD);
  }

  @Test
  void testGetSoldItems_Exception() {
    // Arrange
    when(itemRepository.getItemsByStatus(Status.SOLD))
        .thenThrow(new RuntimeException("Unexpected error"));

    // Act
    List<Item> result = itemService.getSoldItems();

    // Assert
    assertTrue(result.isEmpty());
    verify(itemRepository).getItemsByStatus(Status.SOLD);
  }
}
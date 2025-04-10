package no.ntnu.aganBackend.persistence.repository.item;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import no.ntnu.aganBackend.model.entity.item.Item;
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
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
public class ArchivedItemRepositoryTest {

  @Mock
  private JdbcTemplate jdbcTemplate;

  @Mock
  private ItemRepository itemRepository;

  @InjectMocks
  private ArchivedItemRepository archivedItemRepository;

  private Item testItem;
  private final Long validItemId = 1L;
  private final Long validSellerId = 2L;

  @BeforeEach
  void setUp() {
    testItem = new Item();
    testItem.setId(validItemId);
  }

  @Nested
  @DisplayName("Archive Item Tests")
  class ArchiveItemTests {

    @Test
    @DisplayName("Should archive item successfully when item exists and is not already archived")
    void testArchiveItem_Success() throws RepositoryException {
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(1);

      when(jdbcTemplate.update(
              eq("UPDATE items SET archived = TRUE, archived_date = CURRENT_TIMESTAMP WHERE id = ?"),
              eq(validItemId)))
              .thenReturn(1);

      boolean result = archivedItemRepository.archiveItem(validItemId);

      assertTrue(result);
      verify(jdbcTemplate).queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
              eq(Integer.class),
              eq(validItemId));
      verify(jdbcTemplate).update(
              eq("UPDATE items SET archived = TRUE, archived_date = CURRENT_TIMESTAMP WHERE id = ?"),
              eq(validItemId));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when archiving item with null ID")
    void testArchiveItem_NullId() {
      assertThrows(IllegalArgumentException.class,
              () -> archivedItemRepository.archiveItem(null));
    }

    @Test
    @DisplayName("Should throw RepositoryException when item not found or already archived")
    void testArchiveItem_ItemNotFound() {
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(0);

      RepositoryException exception = assertThrows(RepositoryException.class,
              () -> archivedItemRepository.archiveItem(validItemId));
      assertEquals("Error archiving item: Item with ID 1 not found or already archived",
              exception.getMessage());
    }

    @Test
    @DisplayName("Should return false when update fails during archiving")
    void testArchiveItem_UpdateFailed() throws RepositoryException {
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(1);

      when(jdbcTemplate.update(
              eq("UPDATE items SET archived = TRUE, archived_date = CURRENT_TIMESTAMP WHERE id = ?"),
              eq(validItemId)))
              .thenReturn(0);

      boolean result = archivedItemRepository.archiveItem(validItemId);

      assertFalse(result);
    }

    @Test
    @DisplayName("Should propagate RepositoryException on DataAccessException during archiving")
    void testArchiveItem_DataAccessException() {
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(1);

      when(jdbcTemplate.update(anyString(), anyLong()))
              .thenThrow(new DataAccessException("Database error") {});

      assertThrows(RepositoryException.class,
              () -> archivedItemRepository.archiveItem(validItemId));
    }
  }

  @Nested
  @DisplayName("Unarchive Item Tests")
  class UnarchiveItemTests {

    @Test
    @DisplayName("Should unarchive item successfully when item is archived")
    void testUnarchiveItem_Success() throws RepositoryException {
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(1);

      when(jdbcTemplate.update(
              eq("UPDATE items SET archived = FALSE, archived_date = NULL WHERE id = ?"),
              eq(validItemId)))
              .thenReturn(1);

      boolean result = archivedItemRepository.unarchiveItem(validItemId);

      assertTrue(result);
      verify(jdbcTemplate).queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
              eq(Integer.class),
              eq(validItemId));
      verify(jdbcTemplate).update(
              eq("UPDATE items SET archived = FALSE, archived_date = NULL WHERE id = ?"),
              eq(validItemId));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when unarchiving item with null ID")
    void testUnarchiveItem_NullId() {
      assertThrows(IllegalArgumentException.class,
              () -> archivedItemRepository.unarchiveItem(null));
    }

    @Test
    @DisplayName("Should throw NotFoundException when item to unarchive is not found")
    void testUnarchiveItem_ItemNotFound() {
      // Arrange
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(0);

      // Act & Assert
      assertThrows(NotFoundException.class,
              () -> archivedItemRepository.unarchiveItem(validItemId));
    }

    @Test
    @DisplayName("Should return false when update fails during unarchiving")
    void testUnarchiveItem_UpdateFailed() throws RepositoryException {
      // Arrange
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(1);

      when(jdbcTemplate.update(
              eq("UPDATE items SET archived = FALSE, archived_date = NULL WHERE id = ?"),
              eq(validItemId)))
              .thenReturn(0);

      // Act
      boolean result = archivedItemRepository.unarchiveItem(validItemId);

      // Assert
      assertFalse(result);
    }

    @Test
    @DisplayName("Should propagate RepositoryException on DataAccessException during unarchiving")
    void testUnarchiveItem_DataAccessException() {
      when(jdbcTemplate.queryForObject(
              eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
              eq(Integer.class),
              eq(validItemId)))
              .thenReturn(1);

      when(jdbcTemplate.update(anyString(), anyLong()))
              .thenThrow(new DataAccessException("Database error") {});

      assertThrows(RepositoryException.class,
              () -> archivedItemRepository.unarchiveItem(validItemId));
    }
  }

  @Nested
  @DisplayName("Get Archived Items By Seller ID Tests")
  class GetArchivedItemsBySellerIdTests {

    @Test
    @DisplayName("Should return archived items for a valid seller ID")
    void testGetArchivedItemsBySellerId_Success() throws RepositoryException {
      List<Item> expectedItems = new ArrayList<>();
      expectedItems.add(testItem);

      when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
              .thenReturn(expectedItems);

      List<Item> result = archivedItemRepository.getArchivedItemsBySellerId(validSellerId);

      assertEquals(expectedItems, result);
      verify(itemRepository).getItemsByQuery(contains("WHERE i.seller_id = ? AND i.archived = TRUE"),
              eq(validSellerId));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when seller ID is null")
    void testGetArchivedItemsBySellerId_NullId() {
      assertThrows(IllegalArgumentException.class,
              () -> archivedItemRepository.getArchivedItemsBySellerId(null));
    }

    @Test
    @DisplayName("Should return an empty list when no archived items exist for the seller")
    void testGetArchivedItemsBySellerId_EmptyResult() throws RepositoryException {
      when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
              .thenReturn(Collections.emptyList());

      List<Item> result = archivedItemRepository.getArchivedItemsBySellerId(validSellerId);

      assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should propagate RepositoryException on DataAccessException during query for archived items")
    void testGetArchivedItemsBySellerId_DataAccessException() {
      when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
              .thenThrow(new DataAccessException("Database error") {});

      assertThrows(RepositoryException.class,
              () -> archivedItemRepository.getArchivedItemsBySellerId(validSellerId));
    }
  }

  @Nested
  @DisplayName("Get Archived Item By ID Tests")
  class GetArchivedItemByIdTests {

    @Test
    @DisplayName("Should return archived item for a valid item ID")
    void testGetArchivedItemById_Success() throws RepositoryException {
      List<Item> expectedItems = new ArrayList<>();
      expectedItems.add(testItem);

      when(itemRepository.getItemsByQuery(anyString(), eq(validItemId)))
              .thenReturn(expectedItems);

      Item result = archivedItemRepository.getArchivedItemById(validItemId);

      assertEquals(testItem, result);
      verify(itemRepository).getItemsByQuery(contains("WHERE i.id = ? AND i.archived = TRUE"),
              eq(validItemId));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when item ID is null")
    void testGetArchivedItemById_NullId() {
      assertThrows(IllegalArgumentException.class,
              () -> archivedItemRepository.getArchivedItemById(null));
    }

    @Test
    @DisplayName("Should throw NotFoundException when archived item is not found")
    void testGetArchivedItemById_ItemNotFound() {
      when(itemRepository.getItemsByQuery(anyString(), eq(validItemId)))
              .thenReturn(Collections.emptyList());

      assertThrows(NotFoundException.class,
              () -> archivedItemRepository.getArchivedItemById(validItemId));
    }

    @Test
    @DisplayName("Should propagate RepositoryException on DataAccessException during query for archived item by ID")
    void testGetArchivedItemById_DataAccessException() {
      when(itemRepository.getItemsByQuery(anyString(), eq(validItemId)))
              .thenThrow(new DataAccessException("Database error") {});

      assertThrows(RepositoryException.class,
              () -> archivedItemRepository.getArchivedItemById(validItemId));
    }
  }
}

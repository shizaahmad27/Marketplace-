package no.ntnu.aganBackend.persistence.repository.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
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

  @Test
  void testArchiveItem_Success() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
        eq(Integer.class),
        eq(validItemId)))
        .thenReturn(1);

    when(jdbcTemplate.update(
        eq("UPDATE items SET archived = TRUE, archived_date = CURRENT_TIMESTAMP WHERE id = ?"),
        eq(validItemId)))
        .thenReturn(1);

    // Act
    boolean result = archivedItemRepository.archiveItem(validItemId);

    // Assert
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
  void testArchiveItem_NullId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> archivedItemRepository.archiveItem(null));
  }

  @Test
  void testArchiveItem_ItemNotFound() {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
        eq(Integer.class),
        eq(validItemId)))
        .thenReturn(0);

    // Act & Assert
    RepositoryException exception = assertThrows(RepositoryException.class,
        () -> archivedItemRepository.archiveItem(validItemId));
    assertEquals("Error archiving item: Item with ID 1 not found or already archived",
        exception.getMessage());
  }

  @Test
  void testArchiveItem_UpdateFailed() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
        eq(Integer.class),
        eq(validItemId)))
        .thenReturn(1);

    when(jdbcTemplate.update(
        eq("UPDATE items SET archived = TRUE, archived_date = CURRENT_TIMESTAMP WHERE id = ?"),
        eq(validItemId)))
        .thenReturn(0);

    // Act
    boolean result = archivedItemRepository.archiveItem(validItemId);

    // Assert
    assertFalse(result);
  }

  @Test
  void testArchiveItem_DataAccessException() {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE"),
        eq(Integer.class),
        eq(validItemId)))
        .thenReturn(1);

    when(jdbcTemplate.update(anyString(), anyLong()))
        .thenThrow(new DataAccessException("Database error") {
        });

    // Act & Assert
    assertThrows(RepositoryException.class, () -> archivedItemRepository.archiveItem(validItemId));
  }

  @Test
  void testUnarchiveItem_Success() throws RepositoryException {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
        eq(Integer.class),
        eq(validItemId)))
        .thenReturn(1);

    when(jdbcTemplate.update(
        eq("UPDATE items SET archived = FALSE, archived_date = NULL WHERE id = ?"),
        eq(validItemId)))
        .thenReturn(1);

    // Act
    boolean result = archivedItemRepository.unarchiveItem(validItemId);

    // Assert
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
  void testUnarchiveItem_NullId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class, () -> archivedItemRepository.unarchiveItem(null));
  }

  @Test
  void testUnarchiveItem_ItemNotFound() {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
        eq(Integer.class),
        eq(validItemId)))
        .thenReturn(0);

    // Act & Assert
    assertThrows(NotFoundException.class, () -> archivedItemRepository.unarchiveItem(validItemId));
  }

  @Test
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
  void testUnarchiveItem_DataAccessException() {
    // Arrange
    when(jdbcTemplate.queryForObject(
        eq("SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE"),
        eq(Integer.class),
        eq(validItemId)))
        .thenReturn(1);

    when(jdbcTemplate.update(anyString(), anyLong()))
        .thenThrow(new DataAccessException("Database error") {
        });

    // Act & Assert
    assertThrows(RepositoryException.class,
        () -> archivedItemRepository.unarchiveItem(validItemId));
  }

  @Test
  void testGetArchivedItemsBySellerId_Success() throws RepositoryException {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
        .thenReturn(expectedItems);

    // Act
    List<Item> result = archivedItemRepository.getArchivedItemsBySellerId(validSellerId);

    // Assert
    assertEquals(expectedItems, result);
    verify(itemRepository).getItemsByQuery(contains("WHERE i.seller_id = ? AND i.archived = TRUE"),
        eq(validSellerId));
  }

  @Test
  void testGetArchivedItemsBySellerId_NullId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class,
        () -> archivedItemRepository.getArchivedItemsBySellerId(null));
  }

  @Test
  void testGetArchivedItemsBySellerId_EmptyResult() throws RepositoryException {
    // Arrange
    when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
        .thenReturn(Collections.emptyList());

    // Act
    List<Item> result = archivedItemRepository.getArchivedItemsBySellerId(validSellerId);

    // Assert
    assertTrue(result.isEmpty());
  }

  @Test
  void testGetArchivedItemsBySellerId_DataAccessException() {
    // Arrange
    when(itemRepository.getItemsByQuery(anyString(), eq(validSellerId)))
        .thenThrow(new DataAccessException("Database error") {
        });

    // Act & Assert
    assertThrows(RepositoryException.class,
        () -> archivedItemRepository.getArchivedItemsBySellerId(validSellerId));
  }

  @Test
  void testGetArchivedItemById_Success() throws RepositoryException {
    // Arrange
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(testItem);

    when(itemRepository.getItemsByQuery(anyString(), eq(validItemId)))
        .thenReturn(expectedItems);

    // Act
    Item result = archivedItemRepository.getArchivedItemById(validItemId);

    // Assert
    assertEquals(testItem, result);
    verify(itemRepository).getItemsByQuery(contains("WHERE i.id = ? AND i.archived = TRUE"),
        eq(validItemId));
  }

  @Test
  void testGetArchivedItemById_NullId() {
    // Act & Assert
    assertThrows(IllegalArgumentException.class,
        () -> archivedItemRepository.getArchivedItemById(null));
  }

  @Test
  void testGetArchivedItemById_ItemNotFound() {
    // Arrange
    when(itemRepository.getItemsByQuery(anyString(), eq(validItemId)))
        .thenReturn(Collections.emptyList());

    // Act & Assert
    assertThrows(NotFoundException.class,
        () -> archivedItemRepository.getArchivedItemById(validItemId));
  }

  @Test
  void testGetArchivedItemById_DataAccessException() {
    // Arrange
    when(itemRepository.getItemsByQuery(anyString(), eq(validItemId)))
        .thenThrow(new DataAccessException("Database error") {
        });

    // Act & Assert
    assertThrows(RepositoryException.class,
        () -> archivedItemRepository.getArchivedItemById(validItemId));
  }
}
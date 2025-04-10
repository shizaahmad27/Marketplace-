package no.ntnu.aganBackend.service.item.operations;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.item.ArchivedItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ArchivedItemServiceTest {

  @Mock
  private ArchivedItemRepository archivedItemRepository;

  @InjectMocks
  private ArchivedItemService archivedItemService;

  private Item testItem;
  private final Long itemId = 1L;
  private final Long sellerId = 2L;

  @BeforeEach
  void setUp() {
    testItem = new Item();
    testItem.setId(itemId);
    testItem.setName("Test Item");
  }

  @Nested
  @DisplayName("archiveItem Tests")
  class ArchiveItemTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Successfully archives an item")
      void positive() throws RepositoryException {
        when(archivedItemRepository.archiveItem(itemId)).thenReturn(true);

        boolean result = archivedItemService.archiveItem(itemId);

        assertTrue(result);
        verify(archivedItemRepository).archiveItem(itemId);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Fails to archive an item")
      void negative() throws RepositoryException {
        when(archivedItemRepository.archiveItem(itemId)).thenReturn(false);

        boolean result = archivedItemService.archiveItem(itemId);

        assertFalse(result);
        verify(archivedItemRepository).archiveItem(itemId);
      }
    }
  }

  @Nested
  @DisplayName("unarchiveItem Tests")
  class UnarchiveItemTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Successfully unarchives an item")
      void positive() throws RepositoryException {
        when(archivedItemRepository.unarchiveItem(itemId)).thenReturn(true);

        boolean result = archivedItemService.unarchiveItem(itemId);

        assertTrue(result);
        verify(archivedItemRepository).unarchiveItem(itemId);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Fails to unarchive an item")
      void negative() throws RepositoryException {
        when(archivedItemRepository.unarchiveItem(itemId)).thenReturn(false);

        boolean result = archivedItemService.unarchiveItem(itemId);

        assertFalse(result);
        verify(archivedItemRepository).unarchiveItem(itemId);
      }
    }
  }

  @Nested
  @DisplayName("getArchivedItemsBySellerId Tests")
  class GetArchivedItemsBySellerIdTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Returns list of items")
      void positive() throws RepositoryException {
        List<Item> expectedItems = List.of(testItem);
        when(archivedItemRepository.getArchivedItemsBySellerId(sellerId)).thenReturn(expectedItems);

        List<Item> result = archivedItemService.getArchivedItemsBySellerId(sellerId);

        assertEquals(expectedItems, result);
        verify(archivedItemRepository).getArchivedItemsBySellerId(sellerId);
      }

      @Test
      @DisplayName("Returns empty list when no items found")
      void positive_emptyList() throws RepositoryException {
        when(archivedItemRepository.getArchivedItemsBySellerId(sellerId)).thenReturn(new ArrayList<>());

        List<Item> result = archivedItemService.getArchivedItemsBySellerId(sellerId);

        assertTrue(result.isEmpty());
        verify(archivedItemRepository).getArchivedItemsBySellerId(sellerId);
      }
    }
  }

  @Nested
  @DisplayName("getArchivedItemById Tests")
  class GetArchivedItemByIdTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Returns item when found")
      void positive() throws RepositoryException {
        when(archivedItemRepository.getArchivedItemById(itemId)).thenReturn(testItem);

        Item result = archivedItemService.getArchivedItemById(itemId);

        assertEquals(testItem, result);
        verify(archivedItemRepository).getArchivedItemById(itemId);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Returns null when item not found")
      void negative() throws RepositoryException {
        when(archivedItemRepository.getArchivedItemById(itemId)).thenReturn(null);

        Item result = archivedItemService.getArchivedItemById(itemId);

        assertNull(result);
        verify(archivedItemRepository).getArchivedItemById(itemId);
      }
    }
  }
}
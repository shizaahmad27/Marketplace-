package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.*;
import no.ntnu.aganBackend.persistence.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemService itemService;

    private Item testItem;
    private Item testItem2;
    private User seller;
    private User buyer;
    private Category category;
    private Location location;
    private final Long ITEM_ID = 1L;
    private final Long SELLER_ID = 10L;
    private final Long BUYER_ID = 20L;
    private final Long CATEGORY_ID = 100L;
    private final Long LOCATION_ID = 200L;

    @BeforeEach
    void setUp() {
        seller = new User();
        seller.setId(SELLER_ID);

        buyer = new User();
        buyer.setId(BUYER_ID);

        category = new Category();
        category.setId(CATEGORY_ID);

        location = new Location();
        location.setId(LOCATION_ID);

        testItem = new Item();
        testItem.setId(ITEM_ID);
        testItem.setName("Test Item");
        testItem.setBriefDescription("Test Description");  // Changed from setDescription
        testItem.setFullDescription("Full Test Description");  // Added this line
        testItem.setPrice(100.0);
        testItem.setSeller(seller);
        testItem.setBuyer(null);
        testItem.setCategory(category);
        testItem.setLocation(location);
        testItem.setStatus(Status.AVAILABLE);

        testItem2 = new Item();
        testItem2.setId(2L);
        testItem2.setName("Another Item");
        testItem2.setSeller(seller);
        testItem2.setCategory(category);
        testItem2.setLocation(location);
        testItem2.setStatus(Status.AVAILABLE);
    }

    @Nested
    @DisplayName("getAllItems Tests")
    class GetAllItemsTests {
        @Test
        @DisplayName("Returns all items from repository")
        void returnsAllItems() {
            List<Item> items = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(items);

            List<Item> result = itemService.getAllItems();

            assertEquals(2, result.size());
            assertEquals(items, result);
            verify(itemRepository, times(1)).getAllItems();
        }

        @Test
        @DisplayName("Returns empty list when no items exist")
        void returnsEmptyList() {
            when(itemRepository.getAllItems()).thenReturn(new ArrayList<>());

            List<Item> result = itemService.getAllItems();

            assertTrue(result.isEmpty());
            verify(itemRepository, times(1)).getAllItems();
        }
    }

    @Nested
    @DisplayName("deleteItem Tests")
    class DeleteItemTests {
        @Test
        @DisplayName("Positive: deletes item successfully")
        void deleteItemSuccessfully() {
            when(itemRepository.deleteItemById(ITEM_ID)).thenReturn(true);

            boolean result = itemService.deleteItem(ITEM_ID);

            assertTrue(result);
            verify(itemRepository, times(1)).deleteItemById(ITEM_ID);
        }

        @Test
        @DisplayName("Negative: fails to delete item")
        void failsToDeleteItem() {
            when(itemRepository.deleteItemById(ITEM_ID)).thenReturn(false);

            boolean result = itemService.deleteItem(ITEM_ID);

            assertFalse(result);
            verify(itemRepository, times(1)).deleteItemById(ITEM_ID);
        }
    }

    @Nested
    @DisplayName("updateItem Tests")
    class UpdateItemTests {
        @Test
        @DisplayName("Positive: updates item successfully")
        void updateItemSuccessfully() {
            when(itemRepository.updateItem(testItem)).thenReturn(true);

            boolean result = itemService.updateItem(testItem);

            assertTrue(result);
            verify(itemRepository, times(1)).updateItem(testItem);
        }

        @Test
        @DisplayName("Negative: fails when item is null")
        void failsWhenItemIsNull() {
            boolean result = itemService.updateItem(null);

            assertFalse(result);
            verify(itemRepository, never()).updateItem(any());
        }

        @Test
        @DisplayName("Negative: fails when item ID is null")
        void failsWhenItemIdIsNull() {
            testItem.setId(null);

            boolean result = itemService.updateItem(testItem);

            assertFalse(result);
            verify(itemRepository, never()).updateItem(any());
        }

        @Test
        @DisplayName("Negative: fails when repository returns false")
        void failsWhenRepositoryReturnsFalse() {
            when(itemRepository.updateItem(testItem)).thenReturn(false);

            boolean result = itemService.updateItem(testItem);

            assertFalse(result);
            verify(itemRepository, times(1)).updateItem(testItem);
        }
    }

    @Nested
    @DisplayName("getItemsBySellerId Tests")
    class GetItemsBySellerIdTests {
        @Test
        @DisplayName("Returns items for specific seller")
        void returnsItemsForSeller() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.getItemsBySellerId(SELLER_ID);

            assertEquals(2, result.size());
            verify(itemRepository, times(1)).getAllItems();
        }

        @Test
        @DisplayName("Returns empty list when seller has no items")
        void returnsEmptyListForSellerWithNoItems() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.getItemsBySellerId(999L);

            assertTrue(result.isEmpty());
            verify(itemRepository, times(1)).getAllItems();
        }
    }

    @Nested
    @DisplayName("getItemsByCategoryId Tests")
    class GetItemsByCategoryIdTests {
        @Test
        @DisplayName("Returns items for specific category")
        void returnsItemsForCategory() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.getItemsByCategoryId(CATEGORY_ID);

            assertEquals(2, result.size());
            verify(itemRepository, times(1)).getAllItems();
        }

        @Test
        @DisplayName("Returns empty list when category has no items")
        void returnsEmptyListForCategoryWithNoItems() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.getItemsByCategoryId(999L);

            assertTrue(result.isEmpty());
            verify(itemRepository, times(1)).getAllItems();
        }
    }

    @Nested
    @DisplayName("getItemsByLocationId Tests")
    class GetItemsByLocationIdTests {
        @Test
        @DisplayName("Returns items for specific location")
        void returnsItemsForLocation() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.getItemsByLocationId(LOCATION_ID);

            assertEquals(2, result.size());
            verify(itemRepository, times(1)).getAllItems();
        }

        @Test
        @DisplayName("Returns empty list when location has no items")
        void returnsEmptyListForLocationWithNoItems() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.getItemsByLocationId(999L);

            assertTrue(result.isEmpty());
            verify(itemRepository, times(1)).getAllItems();
        }
    }

    @Nested
    @DisplayName("searchItemsByName Tests")
    class SearchItemsByNameTests {
        @Test
        @DisplayName("Returns items matching search term")
        void returnsMatchingItems() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.searchItemsByName("Test");

            assertEquals(1, result.size());
            assertEquals(testItem, result.get(0));
            verify(itemRepository, times(1)).getAllItems();
        }

        @Test
        @DisplayName("Case-insensitive search")
        void caseInsensitiveSearch() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.searchItemsByName("test");

            assertEquals(1, result.size());
            assertEquals(testItem, result.get(0));
            verify(itemRepository, times(1)).getAllItems();
        }

        @Test
        @DisplayName("Returns empty list when no matches")
        void returnsEmptyListForNoMatches() {
            List<Item> allItems = Arrays.asList(testItem, testItem2);
            when(itemRepository.getAllItems()).thenReturn(allItems);

            List<Item> result = itemService.searchItemsByName("nonexistent");

            assertTrue(result.isEmpty());
            verify(itemRepository, times(1)).getAllItems();
        }
    }

    @Nested
    @DisplayName("addItem Tests")
    class AddItemTests {
        @Test
        @DisplayName("Positive: adds item successfully")
        void addsItemSuccessfully() {
            when(itemRepository.addItem(testItem)).thenReturn(true);

            boolean result = itemService.addItem(testItem);

            assertTrue(result);
            verify(itemRepository, times(1)).addItem(testItem);
        }

        @Test
        @DisplayName("Negative: fails when item is null")
        void failsWhenItemIsNull() {
            boolean result = itemService.addItem(null);

            assertFalse(result);
            verify(itemRepository, never()).addItem(any());
        }

        @Test
        @DisplayName("Negative: fails when repository returns false")
        void failsWhenRepositoryReturnsFalse() {
            when(itemRepository.addItem(testItem)).thenReturn(false);

            boolean result = itemService.addItem(testItem);

            assertFalse(result);
            verify(itemRepository, times(1)).addItem(testItem);
        }
    }

    @Nested
    @DisplayName("reserveItem Tests")
    class ReserveItemTests {
        @Test
        @DisplayName("Positive: reserves item successfully")
        void reservesItemSuccessfully() {
            when(itemRepository.reserveItem(ITEM_ID, BUYER_ID)).thenReturn(true);

            boolean result = itemService.reserveItem(ITEM_ID, BUYER_ID);

            assertTrue(result);
            verify(itemRepository, times(1)).reserveItem(ITEM_ID, BUYER_ID);
        }

        @Test
        @DisplayName("Negative: fails to reserve item")
        void failsToReserveItem() {
            when(itemRepository.reserveItem(ITEM_ID, BUYER_ID)).thenReturn(false);

            boolean result = itemService.reserveItem(ITEM_ID, BUYER_ID);

            assertFalse(result);
            verify(itemRepository, times(1)).reserveItem(ITEM_ID, BUYER_ID);
        }
    }

    @Nested
    @DisplayName("markItemAsSold Tests")
    class MarkItemAsSoldTests {
        @Test
        @DisplayName("Positive: marks item as sold successfully")
        void marksItemAsSoldSuccessfully() {
            when(itemRepository.markItemAsSold(ITEM_ID, BUYER_ID)).thenReturn(true);

            boolean result = itemService.markItemAsSold(ITEM_ID, BUYER_ID);

            assertTrue(result);
            verify(itemRepository, times(1)).markItemAsSold(ITEM_ID, BUYER_ID);
        }

        @Test
        @DisplayName("Negative: fails to mark item as sold")
        void failsToMarkItemAsSold() {
            when(itemRepository.markItemAsSold(ITEM_ID, BUYER_ID)).thenReturn(false);

            boolean result = itemService.markItemAsSold(ITEM_ID, BUYER_ID);

            assertFalse(result);
            verify(itemRepository, times(1)).markItemAsSold(ITEM_ID, BUYER_ID);
        }
    }

    @Nested
    @DisplayName("cancelReservation Tests")
    class CancelReservationTests {
        @Test
        @DisplayName("Positive: cancels reservation successfully")
        void cancelsReservationSuccessfully() {
            when(itemRepository.cancelReservation(ITEM_ID)).thenReturn(true);

            boolean result = itemService.cancelReservation(ITEM_ID);

            assertTrue(result);
            verify(itemRepository, times(1)).cancelReservation(ITEM_ID);
        }

        @Test
        @DisplayName("Negative: fails to cancel reservation")
        void failsToCancelReservation() {
            when(itemRepository.cancelReservation(ITEM_ID)).thenReturn(false);

            boolean result = itemService.cancelReservation(ITEM_ID);

            assertFalse(result);
            verify(itemRepository, times(1)).cancelReservation(ITEM_ID);
        }
    }

    @Nested
    @DisplayName("getItemsByStatus Tests")
    class GetItemsByStatusTests {
        @Test
        @DisplayName("Returns items with specified status")
        void returnsItemsWithSpecifiedStatus() {
            List<Item> statusItems = Arrays.asList(testItem);
            when(itemRepository.getItemsByStatus(Status.AVAILABLE)).thenReturn(statusItems);

            List<Item> result = itemService.getItemsByStatus(Status.AVAILABLE);

            assertEquals(1, result.size());
            assertEquals(statusItems, result);
            verify(itemRepository, times(1)).getItemsByStatus(Status.AVAILABLE);
        }

        @Test
        @DisplayName("Returns empty list when no items with status")
        void returnsEmptyListWhenNoItemsWithStatus() {
            when(itemRepository.getItemsByStatus(Status.SOLD)).thenReturn(new ArrayList<>());

            List<Item> result = itemService.getItemsByStatus(Status.SOLD);

            assertTrue(result.isEmpty());
            verify(itemRepository, times(1)).getItemsByStatus(Status.SOLD);
        }
    }

    @Nested
    @DisplayName("Status-Specific Methods Tests")
    class StatusSpecificMethodsTests {
        @Test
        @DisplayName("getAvailableItems delegates to getItemsByStatus")
        void getAvailableItemsDelegates() {
            List<Item> availableItems = Arrays.asList(testItem);
            when(itemRepository.getItemsByStatus(Status.AVAILABLE)).thenReturn(availableItems);

            List<Item> result = itemService.getAvailableItems();

            assertEquals(availableItems, result);
            verify(itemRepository, times(1)).getItemsByStatus(Status.AVAILABLE);
        }

        @Test
        @DisplayName("getReservedItems delegates to getItemsByStatus")
        void getReservedItemsDelegates() {
            List<Item> reservedItems = Arrays.asList(testItem2);
            when(itemRepository.getItemsByStatus(Status.RESERVED)).thenReturn(reservedItems);

            List<Item> result = itemService.getReservedItems();

            assertEquals(reservedItems, result);
            verify(itemRepository, times(1)).getItemsByStatus(Status.RESERVED);
        }

        @Test
        @DisplayName("getSoldItems delegates to getItemsByStatus")
        void getSoldItemsDelegates() {
            List<Item> soldItems = new ArrayList<>();
            when(itemRepository.getItemsByStatus(Status.SOLD)).thenReturn(soldItems);

            List<Item> result = itemService.getSoldItems();

            assertEquals(soldItems, result);
            verify(itemRepository, times(1)).getItemsByStatus(Status.SOLD);
        }
    }
}
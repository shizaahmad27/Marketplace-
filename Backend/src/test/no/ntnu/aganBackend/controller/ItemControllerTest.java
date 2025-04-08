//package no.ntnu.aganBackend.controller;
//
//import no.ntnu.aganBackend.model.entity.item.Item;
//import no.ntnu.aganBackend.model.Status;
//import no.ntnu.aganBackend.service.item.ItemService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNull;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class ItemControllerTest {
//
//    @Mock
//    private ItemService itemService;
//
//    @InjectMocks
//    private ItemController itemController;
//
//    private Item testItem;
//    private final Long ITEM_ID = 1L;
//    private final Long BUYER_ID = 2L;
//    private final Long SELLER_ID = 3L;
//    private final Long CATEGORY_ID = 4L;
//    private final Long LOCATION_ID = 5L;
//
//    @BeforeEach
//    void setUp() {
//        testItem = new Item();
//        testItem.setId(ITEM_ID);
//        testItem.setName("Test Item");
//    }
//
//    @Nested
//    @DisplayName("GET /items Tests")
//    class GetAllItemsTests {
//        @Test
//        @DisplayName("Returns all items from service")
//        void getAllItems() {
//            // Arrange
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getAllItems()).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getAllItems();
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getAllItems();
//        }
//    }
//
//    @Nested
//    @DisplayName("POST /items Tests")
//    class AddItemTests {
//        @Test
//        @DisplayName("Successfully adds item")
//        void addItemSuccess() {
//            // Arrange
//            when(itemService.addItem(testItem)).thenReturn(true);
//
//            // Act
//            ResponseEntity<String> response = itemController.addItem(testItem);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals("Item added successfully", response.getBody());
//            verify(itemService, times(1)).addItem(testItem);
//        }
//
//        @Test
//        @DisplayName("Fails to add item")
//        void addItemFailure() {
//            // Arrange
//            when(itemService.addItem(testItem)).thenReturn(false);
//
//            // Act
//            ResponseEntity<String> response = itemController.addItem(testItem);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertEquals("Failed to add item", response.getBody());
//            verify(itemService, times(1)).addItem(testItem);
//        }
//    }
//
//    @Nested
//    @DisplayName("PUT /items/{id} Tests")
//    class UpdateItemTests {
//        @Test
//        @DisplayName("Successfully updates item")
//        void updateItemSuccess() {
//            // Arrange
//            when(itemService.updateItem(testItem)).thenReturn(true);
//
//            // Act
//            ResponseEntity<String> response = itemController.updateItem(ITEM_ID, testItem);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals("Item updated successfully", response.getBody());
//            verify(itemService, times(1)).updateItem(testItem);
//            assertEquals(ITEM_ID, testItem.getId()); // Verify ID was set
//        }
//
//        @Test
//        @DisplayName("Fails to update item")
//        void updateItemFailure() {
//            // Arrange
//            when(itemService.updateItem(testItem)).thenReturn(false);
//
//            // Act
//            ResponseEntity<String> response = itemController.updateItem(ITEM_ID, testItem);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertEquals("Failed to update item", response.getBody());
//            verify(itemService, times(1)).updateItem(testItem);
//        }
//    }
//
//    @Nested
//    @DisplayName("DELETE /items/{id} Tests")
//    class DeleteItemTests {
//        @Test
//        @DisplayName("Successfully deletes item")
//        void deleteItemSuccess() {
//            // Arrange
//            when(itemService.deleteItem(ITEM_ID)).thenReturn(true);
//
//            // Act
//            ResponseEntity<String> response = itemController.deleteItem(ITEM_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals("Item deleted successfully", response.getBody());
//            verify(itemService, times(1)).deleteItem(ITEM_ID);
//        }
//
//        @Test
//        @DisplayName("Fails to delete item")
//        void deleteItemFailure() {
//            // Arrange
//            when(itemService.deleteItem(ITEM_ID)).thenReturn(false);
//
//            // Act
//            ResponseEntity<String> response = itemController.deleteItem(ITEM_ID);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertEquals("Failed to delete item", response.getBody());
//            verify(itemService, times(1)).deleteItem(ITEM_ID);
//        }
//    }
//
//    @Nested
//    @DisplayName("Status-related operation Tests")
//    class StatusOperationTests {
//        @Test
//        @DisplayName("Successfully marks item as sold")
//        void markItemAsSoldSuccess() {
//            // Arrange
//            when(itemService.markItemAsSold(ITEM_ID, BUYER_ID)).thenReturn(true);
//
//            // Act
//            ResponseEntity<String> response = itemController.markItemAsSold(ITEM_ID, BUYER_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals("Item marked as sold successfully", response.getBody());
//            verify(itemService, times(1)).markItemAsSold(ITEM_ID, BUYER_ID);
//        }
//
//        @Test
//        @DisplayName("Fails to mark item as sold")
//        void markItemAsSoldFailure() {
//            // Arrange
//            when(itemService.markItemAsSold(ITEM_ID, BUYER_ID)).thenReturn(false);
//
//            // Act
//            ResponseEntity<String> response = itemController.markItemAsSold(ITEM_ID, BUYER_ID);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertEquals("Failed to mark item as sold", response.getBody());
//            verify(itemService, times(1)).markItemAsSold(ITEM_ID, BUYER_ID);
//        }
//
//        @Test
//        @DisplayName("Successfully reserves item")
//        void reserveItemSuccess() {
//            // Arrange
//            when(itemService.reserveItem(ITEM_ID, BUYER_ID)).thenReturn(true);
//
//            // Act
//            ResponseEntity<String> response = itemController.reserveItem(ITEM_ID, BUYER_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals("Item reserved successfully", response.getBody());
//            verify(itemService, times(1)).reserveItem(ITEM_ID, BUYER_ID);
//        }
//
//        @Test
//        @DisplayName("Fails to reserve item")
//        void reserveItemFailure() {
//            // Arrange
//            when(itemService.reserveItem(ITEM_ID, BUYER_ID)).thenReturn(false);
//
//            // Act
//            ResponseEntity<String> response = itemController.reserveItem(ITEM_ID, BUYER_ID);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertEquals("Failed to reserve item", response.getBody());
//            verify(itemService, times(1)).reserveItem(ITEM_ID, BUYER_ID);
//        }
//
//        @Test
//        @DisplayName("Successfully cancels reservation")
//        void cancelReservationSuccess() {
//            // Arrange
//            when(itemService.cancelReservation(ITEM_ID)).thenReturn(true);
//
//            // Act
//            ResponseEntity<String> response = itemController.cancelReservation(ITEM_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals("Reservation canceled successfully", response.getBody());
//            verify(itemService, times(1)).cancelReservation(ITEM_ID);
//        }
//
//        @Test
//        @DisplayName("Fails to cancel reservation")
//        void cancelReservationFailure() {
//            // Arrange
//            when(itemService.cancelReservation(ITEM_ID)).thenReturn(false);
//
//            // Act
//            ResponseEntity<String> response = itemController.cancelReservation(ITEM_ID);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertEquals("Failed to cancel reservation", response.getBody());
//            verify(itemService, times(1)).cancelReservation(ITEM_ID);
//        }
//    }
//
//    @Nested
//    @DisplayName("GET items by filter Tests")
//    class ItemsFilterTests {
//        @Test
//        @DisplayName("Gets available items")
//        void getAvailableItems() {
//            // Arrange
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getAvailableItems()).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getAvailableItems();
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getAvailableItems();
//        }
//
//        @Test
//        @DisplayName("Gets reserved items")
//        void getReservedItems() {
//            // Arrange
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getReservedItems()).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getReservedItems();
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getReservedItems();
//        }
//
//        @Test
//        @DisplayName("Gets sold items")
//        void getSoldItems() {
//            // Arrange
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getSoldItems()).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getSoldItems();
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getSoldItems();
//        }
//    }
//
//    @Nested
//    @DisplayName("GET items by criteria Tests")
//    class ItemsByCriteriaTests {
//        @Test
//        @DisplayName("Gets items by status")
//        void getItemsByStatus() {
//            // Arrange
//            String statusStr = "AVAILABLE";
//            Status status = Status.AVAILABLE;
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getItemsByStatus(status)).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getItemsByStatus(statusStr);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getItemsByStatus(status);
//        }
//
//        @Test
//        @DisplayName("Returns bad request for invalid status")
//        void getItemsByInvalidStatus() {
//            // Arrange
//            String invalidStatus = "INVALID_STATUS";
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getItemsByStatus(invalidStatus);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertNull(response.getBody());
//            verify(itemService, never()).getItemsByStatus(any());
//        }
//
//        @Test
//        @DisplayName("Gets items by seller ID")
//        void getItemsBySellerId() {
//            // Arrange
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getItemsBySellerId(SELLER_ID)).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getItemsBySellerId(SELLER_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getItemsBySellerId(SELLER_ID);
//        }
//
//        @Test
//        @DisplayName("Gets items by category ID")
//        void getItemsByCategoryId() {
//            // Arrange
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getItemsByCategoryId(CATEGORY_ID)).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getItemsByCategoryId(CATEGORY_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getItemsByCategoryId(CATEGORY_ID);
//        }
//
//        @Test
//        @DisplayName("Gets items by location ID")
//        void getItemsByLocationId() {
//            // Arrange
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.getItemsByLocationId(LOCATION_ID)).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.getItemsByLocationId(LOCATION_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).getItemsByLocationId(LOCATION_ID);
//        }
//
//        @Test
//        @DisplayName("Gets items by search query")
//        void searchItemsByName() {
//            // Arrange
//            String query = "test";
//            List<Item> items = Arrays.asList(testItem);
//            when(itemService.searchItemsByName(query)).thenReturn(items);
//
//            // Act
//            ResponseEntity<List<Item>> response = itemController.searchItemsByName(query);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(items, response.getBody());
//            verify(itemService, times(1)).searchItemsByName(query);
//        }
//    }
//}
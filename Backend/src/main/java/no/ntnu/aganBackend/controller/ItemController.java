package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Status;
import no.ntnu.aganBackend.persistence.dto.UpdateItemRequestDTO;
import no.ntnu.aganBackend.service.CategoryService;
import no.ntnu.aganBackend.service.ImageService;
import no.ntnu.aganBackend.service.ItemService;
import no.ntnu.aganBackend.service.SearchRecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Item", description = "Endpoints for managing items")
@RestController
@Slf4j
@RequestMapping("/api/items")
public class ItemController {

  @Autowired
  private ItemService itemService;
  @Autowired
  private ImageService imageService;
  @Autowired
  private CategoryService categoryService;

  @Autowired
  private SearchRecommendationService searchRecommendationService;

  private Logger logger = LoggerFactory.getLogger(ItemController.class);

  @Operation(summary = "Retrieve all items", description = "Gets a list of all available items")
  @GetMapping
  public ResponseEntity<Map<String, Object>> getAllItems() {
    logger.info("Getting all items");
    List<Item> items = itemService.getAllItems();
    return ResponseEntity.ok(Map.of("items", items)); //, "images", images));
  }

  @Operation(summary = "Add a new item", description = "Creates a new item and adds it to the database")
  @PostMapping("/add")
  public ResponseEntity<Long> addItem(@RequestBody Item item) {
    logger.info("Adding item: {}", item.getName());
    logger.info("User: {}", item.getSeller().getId());
    try {
      Long itemId = itemService.addItem(item);
      logger.info("Item added with ID: {}", itemId);
      return ResponseEntity.ok(itemId);
    } catch (Exception e) {
      logger.error("Failed to add item", e);
      return ResponseEntity.badRequest().body(null);
    }
  }

  @Operation(summary = "Buy an item", description = "Marks an item as sold and sets the buyer")
  @PostMapping("/buy")
  public ResponseEntity<String> buyItem(@RequestBody Map<String, Object> payload) {
    logger.info("Buying item: {}", payload.get("itemId"));
    logger.info("Buyer ID: {}", payload.get("buyerId"));
    Long itemId = Long.valueOf((String) payload.get("itemId"));
    Long buyerId = Long.valueOf((String) payload.get("buyerId"));
    try {
      itemService.buyItem(itemId, buyerId);
      return ResponseEntity.ok("Item bought successfully");
    } catch (Exception e) {
      logger.error("Failed to buy item", e);
      return ResponseEntity.badRequest().body("Failed to buy item");
    }
  }


  @Operation(summary = "Update an existing item", description = "Updates an item with the provided information")
  @PutMapping("update/{itemId}")
  public ResponseEntity<String> updateItem(@PathVariable("itemId") Long id,
                                           @RequestBody UpdateItemRequestDTO updateRequest) {
    try {
      Item item = itemService.getItemById(id);
      if (item == null) {
        return ResponseEntity.badRequest().body("Item not found");
      }

      item.setName(updateRequest.getName());
      item.setBriefDescription(updateRequest.getBrief_description());
      item.setFullDescription(updateRequest.getFull_description());
      item.setPrice(updateRequest.getPrice());

      if (updateRequest.getCategoryId() != null) {
        Category category = categoryService.getCategoryById(updateRequest.getCategoryId());
        item.setCategory(category);
      }

      // No need to update archivedDate if it isn't part of the DTO

      boolean success = itemService.updateItem(item);
      if (success) {
        return ResponseEntity.ok("Item updated successfully");
      }
      return ResponseEntity.badRequest().body("Failed to update item");
    } catch (Exception e) {
      logger.error("Error updating item: {}", e.getMessage(), e);
      return ResponseEntity.badRequest().body("Error updating item: " + e.getMessage());
    }
  }

  @Operation(summary = "Get recommendations based on an item", description = "Returns a list of recommended items based on the given item ID")
  @GetMapping("/recommendations/{itemId}")
    public ResponseEntity<List<Map<String, Object>>> getRecommendations(@PathVariable("itemId") Long itemId) {
    logger.info("Getting recommendations for item ID: {}", itemId);
    try {
      List<Map<String, Object>> recommendations = searchRecommendationService.generateSuggestionsByItem(itemId);
      return ResponseEntity.ok(recommendations);
    } catch (Exception e) {
        logger.error("Error getting recommendations for item ID: {}", itemId, e);
        return ResponseEntity.badRequest().body(null);
    }
    }

  @Operation(summary = "Delete an item", description = "Deletes an item by its ID")
  @DeleteMapping("/{itemId}")
  public ResponseEntity<String> deleteItem(@PathVariable("itemId") Long id) {
    boolean success = itemService.deleteItem(id);
    if (success) {
      return ResponseEntity.ok("Item deleted successfully");
    } else {
      return ResponseEntity.badRequest().body("Failed to delete item");
    }
  }

  @Operation(summary = "Mark an item as sold", description = "Marks an item as sold by setting a buyer")
  @PostMapping("/{id}/markSold")
  public ResponseEntity<String> markItemAsSold(@PathVariable("id") Long id,
                                               @RequestParam("buyerId") Long buyerId) {
    boolean success = itemService.markItemAsSold(id, buyerId);
    if (success) {
      return ResponseEntity.ok("Item marked as sold successfully");
    }
    return ResponseEntity.badRequest().body("Failed to mark item as sold");
  }

  @Operation(summary = "Reserve an item", description = "Reserves an item for a user")
  @PostMapping("/{id}/reserve")
  public ResponseEntity<String> reserveItem(@PathVariable("id") Long id,
                                            @RequestParam("userId") Long userId) {
    boolean success = itemService.reserveItem(id, userId);
    if (success) {
      return ResponseEntity.ok("Item reserved successfully");
    }
    return ResponseEntity.badRequest().body("Failed to reserve item");
  }

  @Operation(summary = "Cancel a reservation", description = "Cancels a reservation and makes the item available again")
  @PostMapping("/{id}/cancelReservation")
  public ResponseEntity<String> cancelReservation(@PathVariable("id") Long id) {
    boolean success = itemService.cancelReservation(id);
    if (success) {
      return ResponseEntity.ok("Reservation canceled successfully");
    }
    return ResponseEntity.badRequest().body("Failed to cancel reservation");
  }

  @Operation(summary = "Get available items", description = "Returns a list of all available items")
  @GetMapping("/available")
  public ResponseEntity<List<Item>> getAvailableItems() {
    List<Item> items = itemService.getAvailableItems();
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get reserved items", description = "Returns a list of all reserved items")
  @GetMapping("/reserved")
  public ResponseEntity<List<Item>> getReservedItems() {
    List<Item> items = itemService.getReservedItems();
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get sold items", description = "Returns a list of all sold items")
  @GetMapping("/sold")
  public ResponseEntity<List<Item>> getSoldItems() {
    List<Item> items = itemService.getSoldItems();
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get items by status", description = "Returns a list of items with the specified status")
  @GetMapping("/status/{status}")
  public ResponseEntity<List<Item>> getItemsByStatus(@PathVariable("status") String statusStr) {
    try {
      Status status = Status.valueOf(statusStr.toUpperCase());
      List<Item> items = itemService.getItemsByStatus(status);
      return ResponseEntity.ok(items);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @Operation(summary = "Get items by seller ID", description = "Returns a list of items for a given seller")
  @GetMapping("/seller/{sellerId}")
  public ResponseEntity<List<Item>> getItemsBySellerId(@PathVariable("sellerId") Long sellerId) {
    List<Item> items = itemService.getItemsBySellerId(sellerId);
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get items by category ID", description = "Returns a list of items for a given category")
  @GetMapping("/category/{categoryId}")
  public ResponseEntity<List<Item>> getItemsByCategoryId(
      @PathVariable("categoryId") Long categoryId) {
    List<Item> items = itemService.getItemsByCategoryId(categoryId);
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get items by location ID", description = "Returns a list of items for a given location")
  @GetMapping("/location/{locationId}")
  public ResponseEntity<List<Item>> getItemsByLocationId(
      @PathVariable("locationId") Long locationId) {
    List<Item> items = itemService.getItemsByLocationId(locationId);
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Search items by name", description = "Returns a list of items that match the search term")
  @GetMapping("/search")
  public ResponseEntity<List<Item>> searchItemsByName(@RequestParam("query") String query) {
    List<Item> items = itemService.searchItemsByName(query);
    return ResponseEntity.ok(items);
  }

  // In your ItemController.java
  @GetMapping("/{id}")
  public ResponseEntity<Item> getItemById(@PathVariable Long id) {
    Item item = itemService.getItemById(id);
    if (item == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(item);
  }
}
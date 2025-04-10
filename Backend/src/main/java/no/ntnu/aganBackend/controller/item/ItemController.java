package no.ntnu.aganBackend.controller.item;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.enums.Status;
import no.ntnu.aganBackend.persistence.dto.update.UpdateItemRequestDTO;
import no.ntnu.aganBackend.service.content.CategoryService;
import no.ntnu.aganBackend.service.content.SearchRecommendationService;
import no.ntnu.aganBackend.service.item.ItemService;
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
@RequestMapping("/api/items")
public class ItemController {

  private static final Logger LOGGER = LoggerFactory.getLogger(ItemController.class);

  @Autowired
  private ItemService itemService;

  @Autowired
  private CategoryService categoryService;

  @Autowired
  private SearchRecommendationService searchRecommendationService;

  @Operation(summary = "Retrieve all items", description = "Gets a list of all available items")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved all items")
  })
  @GetMapping
  public ResponseEntity<Map<String, Object>> getAllItems() {
    LOGGER.info("Retrieving all items");
    List<Item> items = itemService.getAllItems();
    return ResponseEntity.ok(Map.of("items", items));
  }

  @Operation(summary = "Add a new item", description = "Creates a new item and adds it to the database")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Item successfully added"),
      @ApiResponse(responseCode = "400", description = "Invalid item data provided")
  })
  @PostMapping("/add")
  public ResponseEntity<Long> addItem(@RequestBody Item item) {
    try {
      Long itemId = itemService.addItem(item);
      LOGGER.info("Item added with ID: {}", itemId);
      return ResponseEntity.ok(itemId);
    } catch (Exception e) {
      LOGGER.error("Failed to add item", e);
      return ResponseEntity.badRequest().body(null);
    }
  }

  @Operation(summary = "Gets items by seller ID", description = "Retrieves items for a specific seller")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved items for seller"),
      @ApiResponse(responseCode = "404", description = "Seller not found")
  })
  @GetMapping("/user/{userId}")
  public ResponseEntity<List<Item>> getItemsByUserId(@PathVariable Long userId) {
    LOGGER.info("Retrieving items for user ID: {}", userId);
    List<Item> items = itemService.getItemsByUserId(userId);
    if (items.isEmpty()) {
      LOGGER.warn("No items found for user ID: {}", userId);
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Buy an item", description = "Marks an item as sold and sets the buyer")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Item successfully purchased"),
      @ApiResponse(responseCode = "400", description = "Invalid request or item unavailable")
  })
  @PostMapping("/buy")
  public ResponseEntity<String> buyItem(@RequestBody Map<String, Object> payload) {
    Long itemId = Long.valueOf((String) payload.get("itemId"));
    Long buyerId = Long.valueOf((String) payload.get("buyerId"));
    LOGGER.info("Processing purchase of item ID: {} by user ID: {}", itemId, buyerId);
    try {
      itemService.buyItem(itemId, buyerId);
      return ResponseEntity.ok("Item bought successfully");
    } catch (Exception e) {
      LOGGER.error("Failed to buy item", e);
      return ResponseEntity.badRequest().body("Failed to buy item");
    }
  }

  @Operation(summary = "Update an existing item", description = "Updates an item with the provided information")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Item successfully updated"),
      @ApiResponse(responseCode = "400", description = "Invalid data or item not found"),
      @ApiResponse(responseCode = "404", description = "Item not found")
  })
  @PutMapping("update/{itemId}")
  public ResponseEntity<String> updateItem(@PathVariable("itemId") Long id,
                                           @RequestBody UpdateItemRequestDTO updateRequest) {
    LOGGER.info("Updating item with ID: {}", id);
    try {
      Item item = itemService.getItemById(id);
      if (item == null) {
        LOGGER.warn("Item not found with ID: {}", id);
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

      boolean success = itemService.updateItem(item);
      if (success) {
        LOGGER.info("Item updated successfully with ID: {}", id);
        return ResponseEntity.ok("Item updated successfully");
      }
      LOGGER.error("Failed to update item with ID: {}", id);
      return ResponseEntity.badRequest().body("Failed to update item");
    } catch (Exception e) {
      LOGGER.error("Error updating item with ID {}: {}", id, e.getMessage(), e);
      return ResponseEntity.badRequest().body("Error updating item: " + e.getMessage());
    }
  }

  @Operation(summary = "Get recommendations based on an item", description = "Returns a list of recommended items based on the given item ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved recommendations"),
      @ApiResponse(responseCode = "400", description = "Invalid item ID or error generating recommendations"),
      @ApiResponse(responseCode = "404", description = "Item not found")
  })
  @GetMapping("/recommendations/{itemId}")
  public ResponseEntity<List<Map<String, Object>>> getRecommendations(
      @PathVariable("itemId") Long itemId) {
    LOGGER.info("Getting recommendations for item ID: {}", itemId);
    try {
      List<Map<String, Object>> recommendations =
          searchRecommendationService.generateSuggestionsByItem(itemId);
      return ResponseEntity.ok(recommendations);
    } catch (Exception e) {
      LOGGER.error("Error getting recommendations for item ID: {}", itemId, e);
      return ResponseEntity.badRequest().body(null);
    }
  }

  @Operation(summary = "Delete an item", description = "Deletes an item by its ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Item successfully deleted"),
      @ApiResponse(responseCode = "400", description = "Failed to delete item"),
      @ApiResponse(responseCode = "404", description = "Item not found")
  })
  @DeleteMapping("/{itemId}")
  public ResponseEntity<String> deleteItem(@PathVariable("itemId") Long id) {
    LOGGER.info("Deleting item with ID: {}", id);
    boolean success = itemService.deleteItem(id);
    if (success) {
      LOGGER.info("Item deleted successfully with ID: {}", id);
      return ResponseEntity.ok("Item deleted successfully");
    } else {
      LOGGER.error("Failed to delete item with ID: {}", id);
      return ResponseEntity.badRequest().body("Failed to delete item");
    }
  }

  @Operation(summary = "Mark an item as sold", description = "Marks an item as sold by setting a buyer")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Item successfully marked as sold"),
      @ApiResponse(responseCode = "400", description = "Invalid request"),
      @ApiResponse(responseCode = "404", description = "Item not found")
  })
  @PostMapping("/{id}/markSold")
  public ResponseEntity<String> markItemAsSold(@PathVariable("id") Long id,
                                               @RequestParam("buyerId") Long buyerId) {
    LOGGER.info("Marking item with ID: {} as sold to buyer ID: {}", id, buyerId);
    boolean success = itemService.markItemAsSold(id, buyerId);
    if (success) {
      return ResponseEntity.ok("Item marked as sold successfully");
    }
    LOGGER.error("Failed to mark item with ID: {} as sold", id);
    return ResponseEntity.badRequest().body("Failed to mark item as sold");
  }

  @Operation(summary = "Get available items", description = "Returns a list of all available items")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved available items")
  })
  @GetMapping("/available")
  public ResponseEntity<List<Item>> getAvailableItems() {
    LOGGER.info("Retrieving all available items");
    List<Item> items = itemService.getAvailableItems();
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get sold items", description = "Returns a list of all sold items")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved sold items")
  })
  @GetMapping("/sold")
  public ResponseEntity<List<Item>> getSoldItems() {
    LOGGER.info("Retrieving all sold items");
    List<Item> items = itemService.getSoldItems();
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get items by status", description = "Returns a list of items with the specified status")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved items"),
      @ApiResponse(responseCode = "400", description = "Invalid status provided")
  })
  @GetMapping("/status/{status}")
  public ResponseEntity<List<Item>> getItemsByStatus(@PathVariable("status") String statusStr) {
    LOGGER.info("Retrieving items with status: {}", statusStr);
    try {
      Status status = Status.valueOf(statusStr.toUpperCase());
      List<Item> items = itemService.getItemsByStatus(status);
      return ResponseEntity.ok(items);
    } catch (IllegalArgumentException e) {
      LOGGER.error("Invalid status provided: {}", statusStr);
      return ResponseEntity.badRequest().build();
    }
  }

  @Operation(summary = "Get items by seller ID", description = "Returns a list of items for a given seller")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved items")
  })
  @GetMapping("/seller/{sellerId}")
  public ResponseEntity<List<Item>> getItemsBySellerId(@PathVariable("sellerId") Long sellerId) {
    LOGGER.info("Retrieving items for seller ID: {}", sellerId);
    List<Item> items = itemService.getItemsBySellerId(sellerId);
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get items by category ID", description = "Returns a list of items for a given category")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved items")
  })
  @GetMapping("/category/{categoryId}")
  public ResponseEntity<List<Item>> getItemsByCategoryId(
      @PathVariable("categoryId") Long categoryId) {
    LOGGER.info("Retrieving items for category ID: {}", categoryId);
    List<Item> items = itemService.getItemsByCategoryId(categoryId);
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get items by location ID", description = "Returns a list of items for a given location")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved items")
  })
  @GetMapping("/location/{locationId}")
  public ResponseEntity<List<Item>> getItemsByLocationId(
      @PathVariable("locationId") Long locationId) {
    LOGGER.info("Retrieving items for location ID: {}", locationId);
    List<Item> items = itemService.getItemsByLocationId(locationId);
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Search items by name", description = "Returns a list of items that match the search term")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved items")
  })
  @GetMapping("/search")
  public ResponseEntity<List<Item>> searchItemsByName(@RequestParam("query") String query) {
    LOGGER.info("Searching for items with query: {}", query);
    List<Item> items = itemService.searchItemsByName(query);
    return ResponseEntity.ok(items);
  }

  @Operation(summary = "Get item by ID", description = "Returns a specific item by its ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved the item"),
      @ApiResponse(responseCode = "404", description = "Item not found")
  })
  @GetMapping("/{id}")
  public ResponseEntity<Item> getItemById(@PathVariable Long id) {
    LOGGER.info("Retrieving item with ID: {}", id);
    Item item = itemService.getItemById(id);
    if (item == null) {
      LOGGER.warn("Item not found with ID: {}", id);
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(item);
  }
}
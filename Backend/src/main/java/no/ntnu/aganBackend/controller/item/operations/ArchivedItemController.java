package no.ntnu.aganBackend.controller.item.operations;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.service.item.operations.ArchivedItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Archive", description = "Endpoints for managing archived items")
@RestController
@RequestMapping("/api/archive")
public class ArchivedItemController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ArchivedItemController.class);
    private final ArchivedItemService archivedItemService;

    @Autowired
    public ArchivedItemController(ArchivedItemService archivedItemService) {
        this.archivedItemService = archivedItemService;
    }

    @Operation(summary = "Archive an item", description = "Moves an item to the archive")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item archived successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to archive item")
    })
    @PostMapping("/items/{id}")
    public ResponseEntity<String> archiveItem(@PathVariable("id") Long itemId) {
        LOGGER.info("Archiving item with ID: {}", itemId);
        if (archivedItemService.archiveItem(itemId)) {
            return ResponseEntity.ok("Item archived successfully");
        } else {
            LOGGER.error("Failed to archive item with ID: {}", itemId);
            return ResponseEntity.badRequest().body("Failed to archive item");
        }
    }

    @Operation(summary = "Unarchive an item", description = "Restores an item from the archive")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item unarchived successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to unarchive item")
    })
    @PostMapping("/items/{id}/restore")
    public ResponseEntity<String> unarchiveItem(@PathVariable("id") Long itemId) {
        LOGGER.info("Unarchiving item with ID: {}", itemId);
        if (archivedItemService.unarchiveItem(itemId)) {
            return ResponseEntity.ok("Item unarchived successfully");
        } else {
            LOGGER.error("Failed to unarchive item with ID: {}", itemId);
            return ResponseEntity.badRequest().body("Failed to unarchive item");
        }
    }

    @Operation(summary = "Get seller's archived items", description = "Retrieves all archived items for a specific seller")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved archived items")
    })
    @GetMapping("/items/seller/{sellerId}")
    public ResponseEntity<List<Item>> getArchivedItemsBySellerId(@PathVariable Long sellerId) {
        LOGGER.info("Getting archived items for seller: {}", sellerId);
        List<Item> archivedItems = archivedItemService.getArchivedItemsBySellerId(sellerId);
        return ResponseEntity.ok(archivedItems);
    }

    @Operation(summary = "Get archived item by ID", description = "Retrieves a specific archived item by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved the archived item"),
        @ApiResponse(responseCode = "404", description = "Archived item not found")
    })
    @GetMapping("/items/{id}")
    public ResponseEntity<Item> getArchivedItemById(@PathVariable("id") Long itemId) {
        LOGGER.info("Getting archived item with ID: {}", itemId);
        Item item = archivedItemService.getArchivedItemById(itemId);
        if (item != null) {
            return ResponseEntity.ok(item);
        } else {
            LOGGER.info("Archived item not found with ID: {}", itemId);
            return ResponseEntity.notFound().build();
        }
    }
}
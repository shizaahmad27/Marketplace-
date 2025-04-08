package no.ntnu.aganBackend.controller.item.operations;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.service.item.operations.ArchivedItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/archive")
public class ArchivedItemController {

    private final ArchivedItemService archivedItemService;

    @Autowired
    public ArchivedItemController(ArchivedItemService archivedItemService) {
        this.archivedItemService = archivedItemService;
    }

    /**
     * Archives an item
     *
     * @param itemId the ID of the item to archive
     * @return ResponseEntity with status and message
     */
    @PostMapping("/items/{id}")
    public ResponseEntity<String> archiveItem(@PathVariable("id") Long itemId) {
        if (archivedItemService.archiveItem(itemId)) {
            return ResponseEntity.ok("Item archived successfully");
        } else {
            return ResponseEntity.badRequest().body("Failed to archive item");
        }
    }

    /**
     * Unarchives an item
     *
     * @param itemId the ID of the item to unarchive
     * @return ResponseEntity with status and message
     */
    @PostMapping("/items/{id}/restore")
    public ResponseEntity<String> unarchiveItem(@PathVariable("id") Long itemId) {
        if (archivedItemService.unarchiveItem(itemId)) {
            return ResponseEntity.ok("Item unarchived successfully");
        } else {
            return ResponseEntity.badRequest().body("Failed to unarchive item");
        }
    }

    /**
     * Gets all archived items for a seller
     *
     * @param sellerId the ID of the seller
     * @return ResponseEntity with list of archived items
     */
    @GetMapping("/items/seller/{sellerId}")
    public ResponseEntity<List<Item>> getArchivedItemsBySellerId(@PathVariable Long sellerId) {
        List<Item> archivedItems = archivedItemService.getArchivedItemsBySellerId(sellerId);
        return ResponseEntity.ok(archivedItems);
    }

    /**
     * Gets an archived item by ID
     *
     * @param itemId the ID of the archived item
     * @return ResponseEntity with the archived item or 404 if not found
     */
    @GetMapping("/items/{id}")
    public ResponseEntity<Item> getArchivedItemById(@PathVariable("id") Long itemId) {
        Item item = archivedItemService.getArchivedItemById(itemId);
        if (item != null) {
            return ResponseEntity.ok(item);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
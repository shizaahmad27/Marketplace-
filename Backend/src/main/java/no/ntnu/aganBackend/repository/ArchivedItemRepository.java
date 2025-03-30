package no.ntnu.aganBackend.repository;

import no.ntnu.aganBackend.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Repository
public class ArchivedItemRepository {

    private final JdbcTemplate template;
    private final ItemRepository itemRepository;
    private static final Logger logger = LoggerFactory.getLogger(ArchivedItemRepository.class);

    private static final String ITEM_COLUMNS =
            "id, name, brief_description, full_description, price, status, " +
            "category_id, location_id, seller_id, buyer_id";

    private static final String FULL_QUERY_BASE =
            "SELECT a.*, c.name as category_name, c.description as category_description, " +
            "l.longitude, l.latitude, " +
            "s.firstname as seller_firstname, s.lastname as seller_lastname, " +
            "s.username as seller_username, s.email as seller_email, s.role as seller_role, " +
            "b.id as buyer_id, b.firstname as buyer_firstname, b.lastname as buyer_lastname, " +
            "b.username as buyer_username, b.email as buyer_email, b.role as buyer_role " +
            "FROM archived_items a " +
            "LEFT JOIN categories c ON a.category_id = c.id " +
            "LEFT JOIN location l ON a.location_id = l.id " +
            "LEFT JOIN users s ON a.seller_id = s.id " +
            "LEFT JOIN users b ON a.buyer_id = b.id ";

    @Autowired
    public ArchivedItemRepository(JdbcTemplate template, ItemRepository itemRepository) {
        this.template = template;
        this.itemRepository = itemRepository;
    }

    /**
     * Archives an item, moving it from items to archived_items
     *
     * @param itemId the ID of the item to archive
     * @return true if successful, false otherwise
     */
    public boolean archiveItem(Long itemId) {
        try {
            // Verify item exists before archiving
            if (!itemExists("items", itemId)) {
                logger.error("Cannot archive item with ID {} - not found", itemId);
                return false;
            }

            // Move item from items to archived_items
            moveItem("items", "archived_items", itemId);
            logger.info("Item with ID {} archived successfully", itemId);
            return true;
        } catch (Exception e) {
            logger.error("Error archiving item with ID {}: {}", itemId, e.getMessage());
            return false;
        }
    }

    /**
     * Unarchives an item, moving it from archived_items back to items
     *
     * @param itemId the ID of the item to unarchive
     * @return true if successful, false otherwise
     */
    public boolean unarchiveItem(Long itemId) {
        try {
            // Verify archived item exists before unarchiving
            if (!itemExists("archived_items", itemId)) {
                logger.error("Cannot unarchive item with ID {} - not found in archived items", itemId);
                return false;
            }

            // Move item from archived_items to items
            moveItem("archived_items", "items", itemId);
            logger.info("Item with ID {} unarchived successfully", itemId);
            return true;
        } catch (Exception e) {
            logger.error("Error unarchiving item with ID {}: {}", itemId, e.getMessage());
            return false;
        }
    }

    /**
     * Gets all archived items for a specific seller
     *
     * @param sellerId the ID of the seller
     * @return List of archived items
     */
    public List<Item> getArchivedItemsBySellerId(Long sellerId) {
        try {
            List<Map<String, Object>> results = template.queryForList(
                    FULL_QUERY_BASE + "WHERE a.seller_id = ?",
                    sellerId);

            return mapResultsToItems(results);
        } catch (Exception e) {
            logger.error("Error retrieving archived items for seller ID {}: {}", sellerId, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Gets an archived item by its ID
     *
     * @param itemId the ID of the archived item
     * @return the archived item, or null if not found
     */
    public Item getArchivedItemById(Long itemId) {
        try {
            List<Map<String, Object>> results = template.queryForList(
                    FULL_QUERY_BASE + "WHERE a.id = ?",
                    itemId);

            if (results.isEmpty()) {
                return null;
            }

            return itemRepository.returnItemByMap(results.getFirst());
        } catch (Exception e) {
            logger.error("Error retrieving archived item with ID {}: {}", itemId, e.getMessage());
            return null;
        }
    }

    /**
     * Checks if an item exists in the specified table
     *
     * @param tableName the table to check (items or archived_items)
     * @param itemId the ID of the item
     * @return true if the item exists, false otherwise
     */
    private boolean itemExists(String tableName, Long itemId) {
        try {
            Integer count = template.queryForObject(
                    "SELECT COUNT(*) FROM " + tableName + " WHERE id = ?",
                    Integer.class,
                    itemId
            );
            return count != null && count > 0;
        } catch (Exception e) {
            logger.error("Error checking if item exists in {}: {}", tableName, e.getMessage());
            return false;
        }
    }

    /**
     * Moves an item from one table to another
     *
     * @param sourceTable the source table (items or archived_items)
     * @param targetTable the target table (archived_items or items)
     * @param itemId the ID of the item to move
     */
    private void moveItem(String sourceTable, String targetTable, Long itemId) {
        // Copy the item to the target table
        template.update(
                "INSERT INTO " + targetTable + " (" + ITEM_COLUMNS + ") " +
                "SELECT " + ITEM_COLUMNS + " " +
                "FROM " + sourceTable + " WHERE id = ?",
                itemId);

        // Remove the item from the source table
        template.update("DELETE FROM " + sourceTable + " WHERE id = ?", itemId);
    }

    /**
     * Maps database results to Item objects
     *
     * @param results the database query results
     * @return a list of Item objects
     */
    private List<Item> mapResultsToItems(List<Map<String, Object>> results) {
        List<Item> items = new ArrayList<>();
        for (Map<String, Object> result : results) {
            items.add(itemRepository.returnItemByMap(result));
        }
        return items;
    }
}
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

    @Autowired
    public ArchivedItemRepository(JdbcTemplate template, ItemRepository itemRepository) {
        this.template = template;
        this.itemRepository = itemRepository;
    }

    /**
     * Archives an item by marking it as archived
     *
     * @param itemId the ID of the item to archive
     * @return true if successful, false otherwise
     */
    public boolean archiveItem(Long itemId) {
        try {
            // Verify item exists and is not already archived
            Integer count = template.queryForObject(
                    "SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE",
                    Integer.class,
                    itemId
            );

            if (count == null || count == 0) {
                logger.error("Cannot archive item with ID {} - not found or already archived", itemId);
                return false;
            }

            // Mark item as archived
            int updated = template.update(
                    "UPDATE items SET archived = TRUE, archived_date = CURRENT_TIMESTAMP WHERE id = ?",
                    itemId);

            if (updated > 0) {
                logger.info("Item with ID {} archived successfully", itemId);
                return true;
            } else {
                logger.error("Failed to archive item with ID {}", itemId);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error archiving item with ID {}: {}", itemId, e.getMessage());
            return false;
        }
    }

    /**
     * Unarchives an item by marking it as not archived
     *
     * @param itemId the ID of the item to unarchive
     * @return true if successful, false otherwise
     */
    public boolean unarchiveItem(Long itemId) {
        try {
            // Verify item exists and is archived
            Integer count = template.queryForObject(
                    "SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE",
                    Integer.class,
                    itemId
            );

            if (count == null || count == 0) {
                logger.error("Cannot unarchive item with ID {} - not found or not archived", itemId);
                return false;
            }

            // Mark item as not archived
            int updated = template.update(
                    "UPDATE items SET archived = FALSE, archived_date = NULL WHERE id = ?",
                    itemId);

            if (updated > 0) {
                logger.info("Item with ID {} unarchived successfully", itemId);
                return true;
            } else {
                logger.error("Failed to unarchive item with ID {}", itemId);
                return false;
            }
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
            return itemRepository.getItemsByQuery(
                    "SELECT i.*, c.name as category_name, c.description as category_description, " +
                    "l.longitude, l.latitude, " +
                    "s.firstname as seller_firstname, s.lastname as seller_lastname, " +
                    "s.username as seller_username, s.email as seller_email, s.role as seller_role, " +
                    "b.id as buyer_id, b.firstname as buyer_firstname, b.lastname as buyer_lastname, " +
                    "b.username as buyer_username, b.email as buyer_email, b.role as buyer_role " +
                    "FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.id " +
                    "LEFT JOIN location l ON i.location_id = l.id " +
                    "LEFT JOIN users s ON i.seller_id = s.id " +
                    "LEFT JOIN users b ON i.buyer_id = b.id " +
                    "WHERE i.seller_id = ? AND i.archived = TRUE",
                    sellerId);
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
            List<Item> items = itemRepository.getItemsByQuery(
                    "SELECT i.*, c.name as category_name, c.description as category_description, " +
                    "l.longitude, l.latitude, " +
                    "s.firstname as seller_firstname, s.lastname as seller_lastname, " +
                    "s.username as seller_username, s.email as seller_email, s.role as seller_role, " +
                    "b.id as buyer_id, b.firstname as buyer_firstname, b.lastname as buyer_lastname, " +
                    "b.username as buyer_username, b.email as buyer_email, b.role as buyer_role " +
                    "FROM items i " +
                    "LEFT JOIN categories c ON i.category_id = c.id " +
                    "LEFT JOIN location l ON i.location_id = l.id " +
                    "LEFT JOIN users s ON i.seller_id = s.id " +
                    "LEFT JOIN users b ON i.buyer_id = b.id " +
                    "WHERE i.id = ? AND i.archived = TRUE",
                    itemId);

            return items.isEmpty() ? null : items.getFirst();
        } catch (Exception e) {
            logger.error("Error retrieving archived item with ID {}: {}", itemId, e.getMessage());
            return null;
        }
    }
}
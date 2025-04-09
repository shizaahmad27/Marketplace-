package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
/**
 * <h3>Archived Item Repository</h3>
 * <p>
 * This repository provides methods for archiving and unarchiving items,
 * as well as retrieving archived items by various criteria. It uses JDBC
 * for database access and delegates to ItemRepository for complex queries.
 * </p>
 *
 * @see Item
 * @see ItemRepository
 * @see JdbcTemplate
 *
 */

@Repository
public class ArchivedItemRepository {
    /**
     * JdbcTemplate instance for executing SQL queries.
     */
    private final JdbcTemplate template;

    /**
     * ItemRepository instance for delegating item-related operations.
     */

    private final ItemRepository itemRepository;

    /**
     * Constructs a new ArchivedItemRepository with the required dependencies.
     *
     * @param template the JDBC template for database operations
     * @param itemRepository the item repository for delegating item-related operations
     */
    @Autowired
    public ArchivedItemRepository(JdbcTemplate template, ItemRepository itemRepository) {
        this.template = template;
        this.itemRepository = itemRepository;
    }

/**
 * Archives an item by marking it as archived in the database.
 *
 * @param itemId the ID of the item to archive
 * @return true if the item was successfully archived
 * @throws IllegalArgumentException if itemId is null
 * @throws RepositoryException if a database error occurs
 * @throws NotFoundException if the item doesn't exist or is already archived
 */
public boolean archiveItem(Long itemId) throws RepositoryException {
    if (itemId == null) {
        RepositoryLogger.logInvalidParameter("item ID cannot be null");
        throw new IllegalArgumentException("Item ID cannot be null");
    }

    try {
        checkIfItemIsNotArchived(itemId);

        int updated = template.update(
                "UPDATE items SET archived = TRUE, archived_date = CURRENT_TIMESTAMP WHERE id = ?",
                itemId);

        if (updated > 0) {
            RepositoryLogger.logOperation("archive item", "Item with ID " + itemId + " archived successfully");
            return true;
        } else {
            RepositoryLogger.logOperationError("archive item", itemId, "No rows affected");
            return false;
        }
    } catch (DataAccessException | NotFoundException e) {
        RepositoryLogger.logOperationError("archive item", itemId, e.getMessage());
        throw new RepositoryException("Error archiving item: " + e.getMessage());
    }
}
    /**
     * Checks if an item exists and is not already archived.
     * <p>
     * This method queries the database to verify that an item with the given ID exists
     * and is not currently archived. If the item doesn't exist or is already archived,
     * a NotFoundException is thrown.
     *
     * @param itemId the ID of the item to check
     * @throws NotFoundException if the item doesn't exist or is already archived
     * @throws DataAccessException if a database error occurs during the query
     */

    private void checkIfItemIsNotArchived(Long itemId) throws NotFoundException {
        Integer count = template.queryForObject(
                "SELECT COUNT(*) FROM items WHERE id = ? AND archived = FALSE",
                Integer.class,
                itemId
        );

        if (count == null || count == 0) {
            RepositoryLogger.logEntityNotFound("item", itemId);
            throw new NotFoundException("Item with ID " + itemId + " not found or already archived");
        }
    }

    /**
 * Unarchives an item by marking it as not archived
 *
 * @param itemId the ID of the item to unarchive
 * @return true if successful, false otherwise
 * @throws IllegalArgumentException if itemId is null
 * @throws RepositoryException if a database error occurs
 * @throws NotFoundException if the item doesn't exist or is not archived
 */
public boolean unarchiveItem(Long itemId) throws RepositoryException {
    if (itemId == null) {
        RepositoryLogger.logInvalidParameter("item ID cannot be null");
        throw new IllegalArgumentException("Item ID cannot be null");
    }

    try {
        checkIfItemIsArchived(itemId);

        int updated = template.update(
                "UPDATE items SET archived = FALSE, archived_date = NULL WHERE id = ?",
                itemId);

        if (updated > 0) {
            RepositoryLogger.logOperation("unarchive item", "Item with ID " + itemId + " unarchived successfully");
            return true;
        } else {
            RepositoryLogger.logOperationError("unarchive item", itemId, "No rows affected");
            return false;
        }
    } catch (DataAccessException e) {
        RepositoryLogger.logOperationError("unarchive item", itemId, e.getMessage());
        throw new RepositoryException("Error unarchiving item: " + e.getMessage());
    }
}

/**
 * Checks if an item exists and is currently archived.
 * <p>
 * This method queries the database to verify that an item with the given ID exists
 * and is currently archived. If the item doesn't exist or is not archived,
 * a NotFoundException is thrown.
 *
 * @param itemId the ID of the item to check
 * @throws NotFoundException if the item doesn't exist or is not archived
 * @throws DataAccessException if a database error occurs during the query
 */

    private void checkIfItemIsArchived(Long itemId) throws NotFoundException {
        Integer count = template.queryForObject(
                "SELECT COUNT(*) FROM items WHERE id = ? AND archived = TRUE",
                Integer.class,
                itemId
        );

        if (count == null || count == 0) {
            RepositoryLogger.logEntityNotFound("item", itemId);
            throw new NotFoundException("Item with ID " + itemId + " not found or not archived");
        }
    }

/**
 * Gets all archived items for a specific seller
 *
 * @param sellerId the ID of the seller
 * @return List of archived items
 * @throws IllegalArgumentException if sellerId is null
 * @throws RepositoryException if a database error occurs
 */
public List<Item> getArchivedItemsBySellerId(Long sellerId) throws RepositoryException {
    if (sellerId == null) {
        RepositoryLogger.logInvalidParameter("seller ID cannot be null");
        throw new IllegalArgumentException("Seller ID cannot be null");
    }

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
    } catch (DataAccessException e) {
        RepositoryLogger.logOperationError("get archived items", sellerId, "Database error: " + e.getMessage());
        throw new RepositoryException("Error retrieving archived items: " + e.getMessage());
    } catch (Exception e) {
        RepositoryLogger.logOperationError("get archived items", sellerId, "Unexpected error: " + e.getMessage());
        throw new RepositoryException("Unexpected error retrieving archived items");
    }
}

   /**
     * Gets an archived item by its ID
     *
     * @param itemId the ID of the archived item to retrieve
     * @return the archived item
     * @throws IllegalArgumentException if itemId is null
     * @throws RepositoryException if a database error occurs
     * @throws NotFoundException if the item doesn't exist or is not archived
     */
    public Item getArchivedItemById(Long itemId) throws RepositoryException {
        if (itemId == null) {
            RepositoryLogger.logInvalidParameter("item ID cannot be null");
            throw new IllegalArgumentException("Item ID cannot be null");
        }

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

            if (items.isEmpty()) {
                RepositoryLogger.logEntityNotFound("archived item", itemId);
                throw new NotFoundException("Archived item with ID " + itemId + " not found");
            }

            RepositoryLogger.logOperation("get archived item", "Retrieved archived item with ID " + itemId);
            return items.getFirst();
        } catch (DataAccessException e) {
            RepositoryLogger.logOperationError("get archived item", itemId, "Database error: " + e.getMessage());
            throw new RepositoryException("Error retrieving archived item: " + e.getMessage());
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            RepositoryLogger.logOperationError("get archived item", itemId, "Unexpected error: " + e.getMessage());
            throw new RepositoryException("Unexpected error retrieving archived item");
        }
    }
}
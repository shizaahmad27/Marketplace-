package no.ntnu.aganBackend.service.item.operations;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.item.ArchivedItemRepository;
import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * <h3>ArchivedItem Service</h3>
 * Service class for handling archived item operations.
 * <p>
 * This service provides methods for archiving and unarchiving items, as well as
 * retrieving archived items by various criteria. It encapsulates all business logic
 * related to item archival and handles exceptions from the repository layer.
 * </p>
 */
@Service
public class ArchivedItemService {

    /**
     * Logger for logging messages
     */
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(ArchivedItemService.class);

    /**
     * ArchivedItemRepository for accessing archived item data
     */
    private final ArchivedItemRepository archivedItemRepository;

    /**
     * Constructs a new ArchivedItemService with the necessary dependencies.
     *
     * @param archivedItemRepository repository for archived item operations
     */
    @Autowired
    public ArchivedItemService(ArchivedItemRepository archivedItemRepository) {
        this.archivedItemRepository = archivedItemRepository;
    }


  /**
     * Archives an item by ID.
     *
     * @param itemId the ID of the item to archive
     * @return true if the item was successfully archived, false otherwise
     */
    public boolean archiveItem(Long itemId) {
        try {
            return archivedItemRepository.archiveItem(itemId);
        } catch (NotFoundException e) {
            logger.error("Cannot archive item: {}", e.getMessage());
            return false;
        } catch (RepositoryException e) {
            logger.error("Failed to archive item: {}", e.getMessage());
            return false;
        }
    }

/**
 * Unarchives an item.
 * <p>
 * Marks an archived item as not archived. Handles exceptions from the repository
 * layer and returns false if the item doesn't exist, is not archived, or if an error occurs.
 *
 * @param itemId the ID of the item to unarchive
 * @return true if successful, false otherwise
 */
public boolean unarchiveItem(Long itemId) {
    try {
        return archivedItemRepository.unarchiveItem(itemId);
    } catch (IllegalArgumentException e) {
        logger.error("Invalid item ID for unarchiving: {}", e.getMessage());
        return false;
    } catch (NotFoundException e) {
        logger.warn("Cannot unarchive item: {}", e.getMessage());
        return false;
    } catch (RepositoryException e) {
        logger.error("Failed to unarchive item {}: {}", itemId, e.getMessage());
        return false;
    }
}
    /**
 * Gets all archived items for a seller.
 * <p>
 * Retrieves all items that have been archived by the specified seller.
 * Handles any exceptions from the repository layer and returns an empty list
 * if there are any errors.
 *
 * @param sellerId the ID of the seller
 * @return List of archived items, or an empty list if errors occur
 */
public List<Item> getArchivedItemsBySellerId(Long sellerId) {
    try {
        return archivedItemRepository.getArchivedItemsBySellerId(sellerId);
    } catch (IllegalArgumentException e) {
        logger.error("Invalid seller ID: {}", e.getMessage());
        return List.of();
    } catch (RepositoryException e) {
        logger.error("Error retrieving archived items for seller {}: {}", sellerId, e.getMessage());
        return List.of();
    }
}
   /**
 * Gets an archived item by ID.
 * <p>
 * Retrieves an archived item with the specified ID. Handles exceptions from
 * the repository layer and returns null if the item is not found or if an error occurs.
 *
 * @param itemId the ID of the archived item
 * @return the archived item or null if not found or if an error occurs
 */
public Item getArchivedItemById(Long itemId) {
    try {
        return archivedItemRepository.getArchivedItemById(itemId);
    } catch (IllegalArgumentException e) {
        logger.error("Invalid item ID: {}", e.getMessage());
        return null;
    } catch (NotFoundException e) {
        logger.warn("Archived item not found: {}", e.getMessage());
        return null;
    } catch (RepositoryException e) {
        logger.error("Error retrieving archived item {}: {}", itemId, e.getMessage());
        return null;
    }
}}
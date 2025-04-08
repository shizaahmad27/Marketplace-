package no.ntnu.aganBackend.service.item.operations;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.persistence.repository.item.ArchivedItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArchivedItemService {

    private final ArchivedItemRepository archivedItemRepository;

    @Autowired
    public ArchivedItemService(ArchivedItemRepository archivedItemRepository) {
        this.archivedItemRepository = archivedItemRepository;
    }

    /**
     * Archives an item
     *
     * @param itemId the ID of the item to archive
     * @return true if successful, false otherwise
     */
    public boolean archiveItem(Long itemId) {
        return archivedItemRepository.archiveItem(itemId);
    }

    /**
     * Unarchives an item
     *
     * @param itemId the ID of the item to unarchive
     * @return true if successful, false otherwise
     */
    public boolean unarchiveItem(Long itemId) {
        return archivedItemRepository.unarchiveItem(itemId);
    }

    /**
     * Gets all archived items for a seller
     *
     * @param sellerId the ID of the seller
     * @return List of archived items
     */
    public List<Item> getArchivedItemsBySellerId(Long sellerId) {
        return archivedItemRepository.getArchivedItemsBySellerId(sellerId);
    }

    /**
     * Gets an archived item by ID
     *
     * @param itemId the ID of the archived item
     * @return the archived item or null if not found
     */
    public Item getArchivedItemById(Long itemId) {
        return archivedItemRepository.getArchivedItemById(itemId);
    }
}
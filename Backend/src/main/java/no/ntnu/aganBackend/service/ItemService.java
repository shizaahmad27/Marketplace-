package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Service class for handling business logic related to Items
 */
@Service
public class ItemService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ItemService.class);

    @Autowired
    private ItemRepository itemRepository;

    /**
     * Retrieves all items from the database
     *
     * @return List of all items
     */
    public List<Item> getAllItems() {
        LOGGER.info("Fetching all items");
        return itemRepository.getAllItems();
    }

    /**
     * Deletes an item by its ID
     *
     * @param itemId the ID of the item to delete
     * @return true if item was successfully deleted, false otherwise
     */
    public boolean deleteItem(Long itemId) {
        LOGGER.info("Deleting item with ID: {}", itemId);
        return itemRepository.deleteItemById(itemId);
    }

    /**
     * Updates an existing item in the database
     *
     * @param item the item with updated information
     * @return true if item was successfully updated, false otherwise
     */
    public boolean updateItem(Item item) {
        if (item == null || item.getId() == null) {
            LOGGER.error("Cannot update item: item or item ID is null");
            return false;
        }

        LOGGER.info("Updating item with ID: {}", item.getId());
        return itemRepository.updateItem(item);
    }


    /**
     * Marks an item as sold by setting a buyer
     *
     * @param itemId the ID of the item
     * @param buyerId the ID of the buyer
     * @return true if the item was successfully marked as sold, false otherwise
     */
    public boolean markItemAsSold(Long itemId, Long buyerId) {
        try {
            List<Item> items = itemRepository.getAllItems();
            Item item = items.stream()
                    .filter(i -> i.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchElementException("Item not found with ID: " + itemId));

            User buyer = new User();
            buyer.setId(buyerId);
            item.setBuyer(buyer);

            LOGGER.info("Marking item ID {} as sold to buyer ID {}", itemId, buyerId);
            return itemRepository.updateItem(item);
        } catch (NoSuchElementException e) {
            LOGGER.error("Failed to mark item as sold: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Finds items by seller ID
     *
     * @param sellerId the ID of the seller
     * @return list of items sold by the specified seller
     */
    public List<Item> getItemsBySellerId(Long sellerId) {
        LOGGER.info("Fetching items for seller ID: {}", sellerId);
        List<Item> allItems = itemRepository.getAllItems();
        return allItems.stream()
                .filter(item -> item.getSeller().getId().equals(sellerId))
                .toList();
    }

    /**
     * Finds items by category ID
     *
     * @param categoryId the ID of the category
     * @return list of items in the specified category
     */
    public List<Item> getItemsByCategoryId(Long categoryId) {
        LOGGER.info("Fetching items for category ID: {}", categoryId);
        List<Item> allItems = itemRepository.getAllItems();
        return allItems.stream()
                .filter(item -> item.getCategory().getId().equals(categoryId))
                .toList();
    }

    /**
     * Finds items by location ID
     *
     * @param locationId the ID of the location
     * @return list of items at the specified location
     */
    public List<Item> getItemsByLocationId(Long locationId) {
        LOGGER.info("Fetching items for location ID: {}", locationId);
        List<Item> allItems = itemRepository.getAllItems();
        return allItems.stream()
                .filter(item -> item.getLocation().getId().equals(locationId))
                .toList();
    }

    /**
     * Searches for items by name (partial match)
     *
     * @param searchTerm the search term to match against item names
     * @return list of items matching the search term
     */
    public List<Item> searchItemsByName(String searchTerm) {
        LOGGER.info("Searching items with term: {}", searchTerm);
        List<Item> allItems = itemRepository.getAllItems();
        return allItems.stream()
                .filter(item -> item.getName().toLowerCase().contains(searchTerm.toLowerCase()))
                .toList();
    }

    /**
     * Adds a new item to the database.
     *
     * @param item the item to be added
     * @return true if the item was successfully added, false otherwise
     */
    public boolean addItem(Item item) {
        if (item == null) {
            LOGGER.error("Cannot add item: item is null");
            return false;
        }
        LOGGER.info("Adding new item: {}", item.getName());
        return itemRepository.addItem(item);
    }

}
package no.ntnu.aganBackend.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The type Item repository.
 */
@Repository
public class ItemRepository {
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);


  @Autowired
  private JdbcTemplate template;
  private LocationRepository locationRepository;
  private CategoryRepository categoryRepository;
  private UserRepository userRepository;


  /**
   * Gets all items.
   *
   * @return the all items
   */
  public List<Item> getAllItems() {
    String sql = "SELECT * FROM items";

    return returnItemsByList(template.queryForList(sql));
  }



  private List<Item> returnItemsByList(List<Map<String, Object>> rows) {
    List<Item> items = new ArrayList<>();

    for (Map<String, Object> row : rows) {
      Item item = new Item(
          Long.parseLong(String.valueOf(row.get("id"))),
          String.valueOf(row.get("name")),
          String.valueOf(row.get("brief_description")),
          String.valueOf(row.get("detailed_description")),
          Double.parseDouble(String.valueOf(row.get("price"))),
//          TODO: ADD STATUS HERE
//          Status.valueOf(String.valueOf(row.get("status"))),
          categoryRepository.findCategoryById(Long.parseLong(String.valueOf(row.get("category_id")))),
          locationRepository.findLocationById(Long.parseLong(String.valueOf(row.get("location_id")))),
          userRepository.findUserById(Long.parseLong(String.valueOf(row.get("seller_id")))),
          userRepository.findUserById(Long.parseLong(String.valueOf(row.get("buyer_id")))));
        items.add(item);

    }
    return items;
  }

  /**
   * Delete item by id boolean.
   *
   * @param itemId the item id
   * @return the boolean
   */
  public boolean deleteItemById(Long itemId) {
    String sql = "DELETE FROM items WHERE id = ?";
    int rowsAffected = template.update(sql, itemId);
    return rowsAffected > 0;
  }

  /**
   * Updates an item with the provided information, keeping existing values for fields not specified.
   *
   * @param item the item with fields to update
   * @return true if the update was successful, false otherwise
   */
/**
   * Update item boolean.
   *
   * @param item the item
   * @return the boolean
   */

  //TODO: THIS IS HELLA LONG
  public boolean updateItem(Item item) {
    try {
      // Først hentes eksisterende data for itemet
      String selectSql = "SELECT * FROM items WHERE id = ?";
      Map<String, Object> existingItemData = template.queryForMap(selectSql, item.getId());

      // Forbered oppdateringsparametere: bruker nye verdier om de er satt, ellers de eksisterende verdiene
      String name = item.getName() != null ? item.getName() : (String) existingItemData.get("name");
      String briefDesc = item.getBriefDescription() != null ? item.getBriefDescription() : (String) existingItemData.get("brief_description");
      String fullDesc = item.getFullDescription() != null ? item.getFullDescription() : (String) existingItemData.get("detailed_description");
      Double price = item.getPrice() != null ? item.getPrice() : (Double) existingItemData.get("price");

      Long categoryId = (item.getCategory() != null && item.getCategory().getId() != null) ?
              item.getCategory().getId() : ((Number) existingItemData.get("category_id")).longValue();

      Long locationId = (item.getLocation() != null && item.getLocation().getId() != null) ?
              item.getLocation().getId() : ((Number) existingItemData.get("location_id")).longValue();

      Long sellerId = (item.getSeller() != null && item.getSeller().getId() != null) ?
              item.getSeller().getId() : ((Number) existingItemData.get("seller_id")).longValue();

      Long buyerId = (item.getBuyer() != null && item.getBuyer().getId() != null) ?
              item.getBuyer().getId() : (existingItemData.get("buyer_id") != null ? ((Number) existingItemData.get("buyer_id")).longValue() : null);

      // Utfør oppdateringen med de sammenslåtte dataene
      String updateSql = "UPDATE items SET name = ?, brief_description = ?, full_description = ?, price = ?, " +
              "category_id = ?, location_id = ?, seller_id = ?, buyer_id = ? WHERE id = ?";

      int rowsAffected = template.update(updateSql,
              name, briefDesc, fullDesc, price, categoryId, locationId, sellerId, buyerId, item.getId());

      logger.info("Updated item with ID: {}", item.getId());
      return rowsAffected > 0;
    } catch (Exception e) {
      logger.error("Failed to update item with ID {}: {}", item.getId(), e.getMessage());
      return false;
    }
  }

  /**
   * Add item boolean.
   *
   * @param item the item
   * @return the boolean
   */

  public boolean addItem(Item item) {
    String sql = "INSERT INTO items (name, brief_description, full_description, price, category_id, location_id, seller_id, buyer_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    int rowsAffected = template.update(sql,
            item.getName(),
            item.getBriefDescription(),
            item.getFullDescription(),
            item.getPrice(),
            item.getCategory().getId(),
            item.getLocation().getId(),
            item.getSeller().getId(),
            (item.getBuyer() != null ? item.getBuyer().getId() : null));
    return rowsAffected > 0;
  }


}
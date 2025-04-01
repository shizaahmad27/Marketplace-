package no.ntnu.aganBackend.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import no.ntnu.aganBackend.model.ItemImage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * The type Item image repository.
 */
@Repository
public class ItemImageRepository {

  private static Logger logger = LoggerFactory.getLogger(ItemImageRepository.class);

  @Autowired
  private JdbcTemplate template;

  private RowMapper itemImageRowMapper = (rs, rowNum) -> {
    ItemImage itemImage = new ItemImage();
    itemImage.setId(rs.getLong("id"));
    itemImage.setImageData(rs.getString("image_data"));
    return itemImage;
  };

  /**
   * Find all list.
   *
   * @return the list
   */
  public List<ItemImage> findAll() {
    logger.info("findAll() called");
    String query = "SELECT * FROM item_images";
    return template.query(query, itemImageRowMapper);
  }

  /**
   * Find by id item image.
   *
   * @param itemId the item id
   * @return the item image
   */

  public List<ItemImage> findAllByItemId(Long itemId) {
    logger.info("findAllByItemId() called with itemId: " + itemId);
    String query = "SELECT * FROM item_images WHERE item_id = ?";
    return template.query(query, new Object[]{itemId}, itemImageRowMapper);
  }

  /**
   * Save an image to the database.
   *
   * @param itemImage the image to save
   * @return the generated ID of the saved image, or null if the operation failed.
   */

  public Long addItemImage(ItemImage itemImage) {
    String sql =
        "INSERT INTO item_images (image_data, item_id) VALUES (?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, itemImage.getImageData());
        ps.setString(2, itemImage.getItem().getId().toString());
        return ps;
      }, keyHolder);

      Number key = keyHolder.getKey();
      logger.info("Saved image with id: {}", key.longValue());
      return key.longValue();
    } catch (Exception e) {
      logger.error("Error saving image: {}", e.getMessage());
      return null;
    }
  }

  public Long deleteItemImageById(Long id) {
    String sql = "DELETE FROM item_images WHERE id = ?";
    try {
      template.update(sql, id);
      logger.info("Deleted image with id: {}", id);
      return id;
    } catch (Exception e) {
      logger.error("Error deleting image with id: {}", id, e);
      return null;
    }
  }
}

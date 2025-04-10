package no.ntnu.aganBackend.persistence.repository.content.image;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;


/**
 * <h3>Image Repository</h3>
 *
 * A repository class for managing image operations including saving, retrieving,
 * and managing primary image status for items.
 *
 * @see no.ntnu.aganBackend.model.entity.content.Image
 * @see org.springframework.stereotype.Repository
 * @see org.springframework.jdbc.core.JdbcTemplate
 */
@Repository
public class ImageRepository {

  /**
   * Logger for tracking repository operations and errors.
   */

  private static Logger logger = LoggerFactory.getLogger(ImageRepository.class);

  /**
   * JdbcTemplate instance for executing SQL queries against the database.
   */
  @Autowired
  private JdbcTemplate template;


  /**
   * ItemRepository for retrieving item information related to images.
   */

  @Autowired
  private ItemRepository itemRepository;

  /**
   * Row mapper for mapping database results to Image objects.
   */

  private final RowMapper<Image> imageRowMapper = (rs, rowNum) -> {
    Image image = new Image();
    image.setId(rs.getLong("id"));
    image.setFilename(rs.getString("filename"));
    image.setFileType(rs.getString("file_type"));
    image.setSize(rs.getLong("size"));
    image.setData(rs.getBytes("data"));
    image.setPrimary(rs.getBoolean("is_primary"));
    try {
      image.setItem(
          rs.getLong("item_id") != 0 ? itemRepository.getItemById(rs.getLong("item_id")) : null);
    } catch (NotFoundException e) {
      throw new RuntimeException(e);
    }
    return image;
  };
  /**
   * Finds primary images for a list of items by their item IDs.
   *
   * @param itemIds a list of item IDs
   * @return a list of primary images associated with the given item IDs
   */
  public List<Image> findPrimaryImagesByItemIds(List<Long> itemIds) {
    String query = "SELECT * FROM images WHERE item_id IN (:itemIds) AND is_primary = true";
    return template.query(query, imageRowMapper, itemIds);
  }


  /**
   * Retrieves all images that are associated with items.
   *
   * @return a list of all images in the database
   */
  public List<Image> findAll() {
    String query = "SELECT * FROM images WHERE item_id is not null";
    return template.query(query, imageRowMapper);
  }

  /**
   * Retrieves all images associated with a specific item.
   *
   * @param itemId the ID of the item
   * @return a list of images associated with the specified item
   */

  public List<Image> findAllByItemId(Long itemId) {
    String query = "SELECT * FROM images WHERE item_id = ?";
    return template.query(query, imageRowMapper, itemId);
  }

  /**
   * Finds the primary image for a specific item.
   *
   * @param itemId the ID of the item
   * @return the primary image for the item, or null if no primary image exists
   */
  public Image findPrimaryImageByItemId(Long itemId) {
    String query = "SELECT * FROM images WHERE item_id = ? AND is_primary = true LIMIT 1";
    List<Image> results = template.query(query, imageRowMapper, itemId);
    return results.isEmpty() ? null : results.getFirst();
  }

  /**
   * Finds the first image associated with a specific item.
   * Useful for getting a representative image when a primary is not designated.
   *
   * @param itemId the ID of the item
   * @return the first image found for the item, or null if no images exist
   */
  public Image findFirstImageByItemId(Long itemId) {
    String query = "SELECT * FROM images WHERE item_id = ? LIMIT 1";
    List<Image> results = template.query(query, imageRowMapper, itemId);

    return results.isEmpty() ? null : results.getFirst();
  }


  /**
   * Finds an image by its unique identifier.
   *
   * @param id the ID of the image to find
   * @return the image if found, null otherwise
   */
  public Image findById(Long id) {
    String query = "SELECT * FROM images WHERE id = ?";
    List<Image> results = template.query(query, imageRowMapper, id);

    return results.isEmpty() ? null : results.getFirst();
  }

  /**
   * Saves a new image to the database.
   * If the image is marked as primary, ensures all other images
   * for the same item are no longer primary.
   *
   * @param image the image entity to save
   * @return the ID of the newly saved image, or null if the operation failed
   */
  public Long save(Image image) {
    logger.info("addItemImage() called with itemImage id: " + image.getId());
    logger.info("addItemImage() called with itemImage item: " + image.getItem().getId());

    String sql =
        "INSERT INTO images (filename, file_type, size, data, is_primary, item_id) VALUES (?, ?, ?, ?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, image.getFilename());
        ps.setString(2, image.getFileType());
        ps.setLong(3, image.getSize());
        ps.setBytes(4, image.getData());
        ps.setBoolean(5, image.isPrimary());
        ps.setLong(6, image.getItem().getId());
        return ps;
      }, keyHolder);

      Number key = keyHolder.getKey();
      logger.info("Saved image with id: {}", key.longValue());

      if (image.isPrimary()) {
        clearOtherPrimaryFlags(key.longValue(), image.getItem().getId());
      }

      return key.longValue();
    } catch (Exception e) {
      logger.error("Error saving image: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Sets an image as the primary image for an item.
   * This will clear the primary status of all other images for the same item.
   *
   * @param imageId the ID of the image to set as primary
   * @param itemId the ID of the item the image is associated with
   * @return true if the operation was successful, false otherwise
   */
  public boolean setImageAsPrimary(Long imageId, Long itemId) {
    try {
      String clearSql = "UPDATE images SET is_primary = false WHERE item_id = ?";
      template.update(clearSql, itemId);

      String setPrimarySql = "UPDATE images SET is_primary = true WHERE id = ? AND item_id = ?";
      int updatedRows = template.update(setPrimarySql, imageId, itemId);

      logger.info("Set image {} as primary for item {}", imageId, itemId);
      return updatedRows > 0;
    } catch (Exception e) {
      logger.error("Error setting image as primary: {}", e.getMessage());
      return false;
    }
  }

  /**
   * Clears the primary flag from all images for an item except for the specified image.
   * Used internally when setting a new image as primary.
   *
   * @param excludeImageId the ID of the image to exclude from the update
   * @param itemId the ID of the item to clear primary flags for
   */

  private void clearOtherPrimaryFlags(Long excludeImageId, Long itemId) {
    String sql = "UPDATE images SET is_primary = false WHERE id != ? AND item_id = ?";
    template.update(sql, excludeImageId, itemId);
    logger.info("Cleared primary flags for other images of item {}", itemId);
  }

  /**
   * Deletes an image by its ID.
   * If the deleted image was primary, attempts to set another image as primary.
   *
   * @param id the ID of the image to delete
   * @return the ID of the deleted image if successful, null otherwise
   */
  public Long deleteItemImageById(Long id) {
    String sql = "DELETE FROM images WHERE id = ?";
    try {
      // Get the image before deleting to check if it's primary
      Image image = findById(id);
      if (image == null) {
        return null;
      }

      template.update(sql, id);
      logger.info("Deleted image with id: {}", id);

      // If this was the primary image, set a new primary image if available
      if (image.isPrimary() && image.getItem() != null) {
        setNewPrimaryImageAfterDelete(image.getItem().getId());
      }

      return id;
    } catch (Exception e) {
      logger.error("Error deleting image with id: {}", id, e);
      return null;
    }
  }


  /**
   * Sets a new primary image after the previous primary image is deleted.
   * Selects the first available image for the item and marks it as primary.
   *
   * @param itemId the ID of the item needing a new primary image
   */

  private void setNewPrimaryImageAfterDelete(Long itemId) {
    // Find the first available image for this item
    Image firstImage = findFirstImageByItemId(itemId);
    if (firstImage != null) {
      setImageAsPrimary(firstImage.getId(), itemId);
    }
  }
}

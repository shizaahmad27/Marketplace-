package no.ntnu.aganBackend.persistence.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import no.ntnu.aganBackend.model.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ItemImageRepository {

  private static Logger logger = LoggerFactory.getLogger(ItemImageRepository.class);

  @Autowired
  private JdbcTemplate template;
  @Autowired
  private ItemRepository itemRepository;
  private final RowMapper<Image> itemImageRowMapper = (rs, rowNum) -> {
    Image image = new Image();
    image.setId(rs.getLong("id"));
    image.setFilename(rs.getString("filename"));
    image.setFileType(rs.getString("file_type"));
    image.setSize(rs.getLong("size"));
    image.setData(rs.getBytes("data"));
    image.setItem(itemRepository.getItemById(rs.getLong("item_id")));
    return image;
  };

  public List<Image> findAll() {
    logger.info("findAll() called");
    String query = "SELECT * FROM images WHERE item_id is not null";
    return template.query(query, itemImageRowMapper);
  }

  public List<Image> findAllByItemId(Long itemId) {
    logger.info("findAllByItemId() called with itemId: " + itemId);
    String query = "SELECT * FROM images WHERE item_id = ?";
    return template.query(query, new Object[] {itemId}, itemImageRowMapper);
  }

  public Long save(Image image) {
    logger.info("addItemImage() called with itemImage id: " + image.getId());
    logger.info("addItemImage() called with itemImage item: " + image.getItem().getId());

    String sql =
        "INSERT INTO images (filename, file_type, size, data, item_id) VALUES (?, ?, ?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, image.getFilename());
        ps.setString(2, image.getFileType());
        ps.setLong(3, image.getSize());
        ps.setBytes(4, image.getData());
        ps.setLong(5, image.getItem().getId());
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
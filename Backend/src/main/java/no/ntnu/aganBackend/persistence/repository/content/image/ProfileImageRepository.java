package no.ntnu.aganBackend.persistence.repository.content.image;

import java.sql.PreparedStatement;
import java.sql.Statement;
import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;


@Repository
public class ProfileImageRepository {
  @Autowired
  private JdbcTemplate template;
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);


  private RowMapper<Image> imageRowMapper = (rs, rowNum) -> {
    Image image = new Image();
    image.setId(rs.getLong("id"));
    image.setFilename(rs.getString("filename"));
    image.setFileType(rs.getString("file_type"));
    image.setSize(rs.getLong("size"));
    image.setData(rs.getBytes("data"));
    return image;
  };


  public Long updateProfilePicture(Image image) {
    logger.info("updateProfilePicture() ");

    String sql =
        "INSERT INTO images (filename, file_type, size, data) VALUES (?, ?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, image.getFilename());
        ps.setString(2, image.getFileType());
        ps.setLong(3, image.getSize());
        ps.setBytes(4, image.getData());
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

  public Boolean deleteProfilePicture(Long imageId) {
    logger.info("deleteProfilePicture() called with imageId: " + imageId);
    String sql = "DELETE FROM images WHERE id = ?";
    try {
      int rowsAffected = template.update(sql, imageId);
      if (rowsAffected > 0) {
        logger.info("Image with id {} deleted successfully", imageId);
        return true;
      } else {
        logger.warn("No image found with id {}", imageId);
        return false;
      }
    } catch (Exception e) {
      logger.error("Error deleting image with id: {}", imageId, e);
      return false;
    }

  }

  public Image findById(Long id) {
    if (id == 0 || id == null) {
      logger.info("findById() called with null id");
      return null;
    }

    logger.info("findById() called with id: " + id);
    String sql = "SELECT * FROM images WHERE id = ?";
    try {
      Image image = template.queryForObject(sql, new Object[] {id}, imageRowMapper);
      if (image == null) {
        logger.info("No image found with id: {}", id);
        return null;
      }
      return image;
    } catch (EmptyResultDataAccessException e) {
      logger.info("No image found with id: {}", id);
      return null;
    } catch (Exception e) {
      logger.error("Error finding image with id: {}", id, e);
      return null;
    }
  }
}

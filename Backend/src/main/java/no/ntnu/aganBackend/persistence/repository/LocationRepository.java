package no.ntnu.aganBackend.persistence.repository;

import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * The type Location repository.
 */
@Repository
public class LocationRepository {
  private static final Logger logger = LoggerFactory.getLogger(LocationRepository.class);

  @Autowired
  private JdbcTemplate template;

  public Location findLocationById(Long id) {
    String sql = "SELECT * FROM location WHERE id = ?";
    try {
      List<Map<String, Object>> result = template.queryForList(sql, id);

      if (result.isEmpty()) {
        logger.error("No location found with id: {}", id);
        return null;
      }

      System.out.println("Location data: " + result.getFirst());

      logger.info("Location with id {} is retrieved!", id);
      return new Location(
              id,
              result.getFirst().get("longitude").toString(),
              result.getFirst().get("latitude").toString()
      );
    } catch (Exception e) {
      logger.error("Could not find location with id: {}", id, e);
      return null;
    }
  }
}

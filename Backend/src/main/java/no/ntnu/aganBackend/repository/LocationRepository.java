package no.ntnu.aganBackend.repository;

import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.model.User;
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
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
  @Autowired
  private JdbcTemplate template;

  /**
   * Find location by id location.
   *
   * @param id the id
   * @return the location
   */
  public Location findLocationById(Long id) {
    String sql = "SELECT * FROM location WHERE id = ?; ";
    try {
      List<Map<String, Object>> result = template.queryForList(sql, id);

      System.out.println(result.getFirst().get("username").toString());


      logger.info("Location with id {} is retrieved!", id);
      return new Location(id,
          result.getFirst().get("longitude").toString(),
          result.getFirst().get("latitude").toString());
    } catch (Exception e) {
      logger.error("Could not find user with location: {}", id);
      return null;
    }
  }
}
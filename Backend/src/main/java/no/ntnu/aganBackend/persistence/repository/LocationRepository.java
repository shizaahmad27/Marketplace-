package no.ntnu.aganBackend.persistence.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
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
//      logger.info("Location with id {} is retrieved!", id);
      return template.query(sql, new Object[]{id}, rs -> {
        if (rs.next()) {
          return new Location(
              rs.getLong("id"),
              rs.getString("longitude"),
              rs.getString("latitude"),
              rs.getString("address"),
              rs.getString("city"),
              rs.getString("country"),
              rs.getString("area_code")
          );
        } else {
          return null;
        }
      });
    } catch (Exception e) {
      logger.error("Could not find location with id: {}", id, e);
      return null;
    }
  }

  public Long save(Location location) {
    String sql =
        "INSERT INTO location (longitude, latitude, address, city, area_code, country) " +
            "VALUES (?, ?, ?, ?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    logger.info("Location with id {} is saved!", location.getId());
    logger.info("Location with longitude {} and latitude {} is saved!", location.getLongitude(), location.getLatitude());
    logger.info("Location with address {} and city {} is saved!", location.getAddress(), location.getCity());
    logger.info("Location with area code {} and country {} is saved!", location.getAreaCode(), location.getCountry());


    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, location.getLongitude());
        ps.setString(2, location.getLatitude());
        ps.setString(3, location.getAddress());
        ps.setString(4, location.getCity());
        ps.setString(5, location.getAreaCode());
        ps.setString(6, location.getCountry());
        return ps;
      }, keyHolder);
      return keyHolder.getKey().longValue();
    } catch (Exception e) {
      logger.error("Could not save location", e);
      return null;
    }
  }
}

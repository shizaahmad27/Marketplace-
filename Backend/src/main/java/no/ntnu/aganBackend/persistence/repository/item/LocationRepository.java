package no.ntnu.aganBackend.persistence.repository.item;

import java.sql.PreparedStatement;
import java.sql.Statement;

import no.ntnu.aganBackend.model.entity.item.Location;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * <h3>Location Repository</h3>
 * Repository class for managing location data in the database.
 * <p>
 * This class provides methods to create, retrieve, and manipulate location
 * data through JDBC operations. Locations represent geographic information
 * for items in the system.
 *
 * @see JdbcTemplate
 *
 */
@Repository
public class LocationRepository {

  /**
   * JDBC template for database operations.
   * Used to execute SQL queries and update statements for bookmark management.
   */

  @Autowired
  private JdbcTemplate template;
/**
 * Finds a location by its ID.
 * <p>
 * Retrieves a location entity from the database based on the provided ID.
 *
 * @param id the ID of the location to retrieve
 * @return the location entity, or null if no location exists with that ID
 * @throws IllegalArgumentException if id is null
 * @throws RepositoryException if a database error occurs
 */
public Location findLocationById(Long id) throws RepositoryException {
    if (id == null) {
      RepositoryLogger.logInvalidParameter("Location ID cannot be null");
        throw new IllegalArgumentException("Location ID cannot be null");
    }

    try {
        String sql = "SELECT * FROM location WHERE id = ?";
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
                RepositoryLogger.logOperationError("FindlocationById", id, "Location with ID not found");
                return null;
            }
        });
    } catch (Exception e) {
        RepositoryLogger.logOperationError("findLocationById", id, "Database error: " + e.getMessage());
        throw new RepositoryException("Error finding location: " + e.getMessage());
    }
}

  /**
   * Saves a new location to the database.
   *
   * @param location the location entity to save
   * @return the ID of the saved location
   * @throws IllegalArgumentException if location is null
   * @throws RepositoryException if a database error occurs
   */

  public Long save(Location location) throws RepositoryException {
    if (location == null) {
      RepositoryLogger.logInvalidParameter("location cannot be null");
      throw new IllegalArgumentException("Location cannot be null");
    }

    String sql =
            "INSERT INTO location (longitude, latitude, address, city, area_code, country) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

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
      RepositoryLogger.logOperationError("save location",
              null, "Database error: " + e.getMessage());
      throw new RepositoryException("Error saving location: " + e.getMessage());
    }
  }

}

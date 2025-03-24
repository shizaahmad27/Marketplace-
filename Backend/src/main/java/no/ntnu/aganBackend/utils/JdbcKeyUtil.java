package no.ntnu.aganBackend.utils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class JdbcKeyUtil {

  private static final Logger logger = LoggerFactory.getLogger(JdbcKeyUtil.class);

  /**
   * Executes an update using the provided PreparedStatement and returns the generated key.
   *
   * @param conn the database connection
   * @param ps the prepared statement with Statement.RETURN_GENERATED_KEYS set
   * @return the generated key as a Long
   * @throws SQLException if the update fails or no key is generated
   */
  public static Long executeUpdateAndReturnKey(Connection conn, PreparedStatement ps) throws SQLException {
    int affectedRows = ps.executeUpdate();
    if (affectedRows == 0) {
      throw new SQLException("Creating entity failed, no rows affected.");
    }
    try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
      if (generatedKeys.next()) {
        return generatedKeys.getLong(1);
      } else {
        throw new SQLException("Creating entity failed, no ID obtained.");
      }
    }
  }
}

package no.ntnu.aganBackend.persistence.repository.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import no.ntnu.aganBackend.model.entity.item.Location;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@ExtendWith(MockitoExtension.class)
public class LocationRepositoryTest {

  @Mock
  private JdbcTemplate template;

  @InjectMocks
  private LocationRepository locationRepository;

  private Location testLocation;
  private Long locationId = 1L;

  @BeforeEach
  void setUp() {
    // Create test location
    testLocation = new Location(
        locationId,
        "10.123456",
        "60.123456",
        "123 Test Street",
        "Test City",
        "Test Country",
        "12345"
    );
  }

  @Nested
  @DisplayName("findLocationById Tests")
  class FindLocationByIdTests {

    @Test
    @DisplayName("Positive: returns location when exists")
    void positive() throws RepositoryException {
      // Mock the template.query method to return a location
      when(template.query(
          eq("SELECT * FROM location WHERE id = ?"),
          eq(new Object[]{locationId}),
          any(ResultSetExtractor.class)
      )).thenAnswer(invocation -> {
        ResultSetExtractor<Location> extractor = invocation.getArgument(2);

        // Create a mock ResultSet to return our test data
        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(true).thenReturn(false); // Return true once, then false
        when(rs.getLong("id")).thenReturn(locationId);
        when(rs.getString("longitude")).thenReturn("10.123456");
        when(rs.getString("latitude")).thenReturn("60.123456");
        when(rs.getString("address")).thenReturn("123 Test Street");
        when(rs.getString("city")).thenReturn("Test City");
        when(rs.getString("country")).thenReturn("Test Country");
        when(rs.getString("area_code")).thenReturn("12345");

        return extractor.extractData(rs);
      });

      Location result = locationRepository.findLocationById(locationId);

      assertNotNull(result);
      assertEquals(locationId, result.getId());
      assertEquals("10.123456", result.getLongitude());
      assertEquals("60.123456", result.getLatitude());
      assertEquals("123 Test Street", result.getAddress());
      assertEquals("Test City", result.getCity());
      assertEquals("Test Country", result.getCountry());
      assertEquals("12345", result.getAreaCode());
    }

    @Test
    @DisplayName("Positive: returns null when location doesn't exist")
    void positive_locationNotFound() throws RepositoryException {
      // Mock the template.query method to return null
      when(template.query(
          eq("SELECT * FROM location WHERE id = ?"),
          eq(new Object[]{locationId}),
          any(ResultSetExtractor.class)
      )).thenAnswer(invocation -> {
        ResultSetExtractor<Location> extractor = invocation.getArgument(2);

        // Create a mock ResultSet with no data
        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(false);

        return extractor.extractData(rs);
      });

      Location result = locationRepository.findLocationById(locationId);

      assertNull(result);
    }

    @Test
    @DisplayName("Negative: throws IllegalArgumentException for null ID")
    void negative_nullId() {
      assertThrows(IllegalArgumentException.class, () -> {
        locationRepository.findLocationById(null);
      });
    }

    @Test
    @DisplayName("Negative: throws RepositoryException for database error")
    void negative_databaseError() {
      // Mock the template.query method to throw an exception
      when(template.query(
          eq("SELECT * FROM location WHERE id = ?"),
          eq(new Object[]{locationId}),
          any(ResultSetExtractor.class)
      )).thenThrow(new DataAccessException("Database error") {});

      assertThrows(RepositoryException.class, () -> {
        locationRepository.findLocationById(locationId);
      });
    }
  }

  @Nested
  @DisplayName("save Tests")
  class SaveTests {

    @Test
    @DisplayName("Positive: successfully saves location")
    void positive() throws RepositoryException {
      // Create a location to save (without ID)
      Location locationToSave = new Location(
          null,
          "10.123456",
          "60.123456",
          "123 Test Street",
          "Test City",
          "Test Country",
          "12345"
      );

      // Mock the template.update method to simulate successful save
      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            KeyHolder keyHolder = invocation.getArgument(1);

            // Verify SQL parameters
            Connection mockConn = mock(Connection.class);
            PreparedStatement mockPs = mock(PreparedStatement.class);
            when(mockConn.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(mockPs);

            creator.createPreparedStatement(mockConn);

            // Verify the parameters are set correctly
            verify(mockPs).setString(1, "10.123456");
            verify(mockPs).setString(2, "60.123456");
            verify(mockPs).setString(3, "123 Test Street");
            verify(mockPs).setString(4, "Test City");
            verify(mockPs).setString(5, "12345");
            verify(mockPs).setString(6, "Test Country");

            // Set generated key
            ((GeneratedKeyHolder) keyHolder).getKeyList().add(java.util.Map.of("", 999L));
            return 1;
          });

      Long result = locationRepository.save(locationToSave);

      assertNotNull(result);
      assertEquals(999L, result);
    }

    @Test
    @DisplayName("Negative: throws IllegalArgumentException for null location")
    void negative_nullLocation() {
      assertThrows(IllegalArgumentException.class, () -> {
        locationRepository.save(null);
      });
    }

    @Test
    @DisplayName("Negative: throws RepositoryException for database error")
    void negative_databaseError() {
      // Mock the template.update method to throw an exception
      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenThrow(new DataAccessException("Database error") {});

      assertThrows(RepositoryException.class, () -> {
        locationRepository.save(testLocation);
      });
    }
  }

  @Nested
  @DisplayName("Edge Cases")
  class EdgeCases {

    @Test
    @DisplayName("Test findLocationById with empty coordinates")
    void findLocationById_emptyCoordinates() throws RepositoryException {
      // Mock the template.query method to return a location with empty coordinates
      when(template.query(
          eq("SELECT * FROM location WHERE id = ?"),
          eq(new Object[]{locationId}),
          any(ResultSetExtractor.class)
      )).thenAnswer(invocation -> {
        ResultSetExtractor<Location> extractor = invocation.getArgument(2);

        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(true).thenReturn(false);
        when(rs.getLong("id")).thenReturn(locationId);
        when(rs.getString("longitude")).thenReturn("");
        when(rs.getString("latitude")).thenReturn("");
        when(rs.getString("address")).thenReturn("123 Test Street");
        when(rs.getString("city")).thenReturn("Test City");
        when(rs.getString("country")).thenReturn("Test Country");
        when(rs.getString("area_code")).thenReturn("12345");

        return extractor.extractData(rs);
      });

      Location result = locationRepository.findLocationById(locationId);

      assertNotNull(result);
      assertEquals("", result.getLongitude());
      assertEquals("", result.getLatitude());
    }

    @Test
    @DisplayName("Test save with very long address")
    void save_veryLongAddress() throws RepositoryException {
      // Create a location with very long address
      StringBuilder longAddress = new StringBuilder();
      for (int i = 0; i < 500; i++) {
        longAddress.append("A");
      }

      Location locationWithLongAddress = new Location(
          null,
          "10.123456",
          "60.123456",
          longAddress.toString(),
          "Test City",
          "Test Country",
          "12345"
      );

      // Mock the template.update method
      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            KeyHolder keyHolder = invocation.getArgument(1);

            Connection mockConn = mock(Connection.class);
            PreparedStatement mockPs = mock(PreparedStatement.class);
            when(mockConn.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(mockPs);

            creator.createPreparedStatement(mockConn);

            // Verify the long address is set
            verify(mockPs).setString(3, longAddress.toString());

            ((GeneratedKeyHolder) keyHolder).getKeyList().add(java.util.Map.of("", 999L));
            return 1;
          });

      Long result = locationRepository.save(locationWithLongAddress);

      assertNotNull(result);
      assertEquals(999L, result);
    }

    @Test
    @DisplayName("Test save with null fields")
    void save_nullFields() throws RepositoryException {
      // Create a location with some null fields
      Location locationWithNulls = new Location(
          null,
          "10.123456",
          "60.123456",
          null,  // null address
          null,  // null city
          "Test Country",
          null   // null area code
      );

      // Mock the template.update method
      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            KeyHolder keyHolder = invocation.getArgument(1);

            Connection mockConn = mock(Connection.class);
            PreparedStatement mockPs = mock(PreparedStatement.class);
            when(mockConn.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(mockPs);

            creator.createPreparedStatement(mockConn);

            // Verify null values are handled correctly
            verify(mockPs).setString(3, null);
            verify(mockPs).setString(4, null);
            verify(mockPs).setString(5, null);

            ((GeneratedKeyHolder) keyHolder).getKeyList().add(java.util.Map.of("", 999L));
            return 1;
          });

      Long result = locationRepository.save(locationWithNulls);

      assertNotNull(result);
      assertEquals(999L, result);
    }
  }

  @Nested
  @DisplayName("Special Cases")
  class SpecialCases {

    @Test
    @DisplayName("Test findLocationById with special characters in result")
    void findLocationById_specialCharacters() throws RepositoryException {
      // Mock the template.query method to return a location with special characters
      when(template.query(
          eq("SELECT * FROM location WHERE id = ?"),
          eq(new Object[]{locationId}),
          any(ResultSetExtractor.class)
      )).thenAnswer(invocation -> {
        ResultSetExtractor<Location> extractor = invocation.getArgument(2);

        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(true).thenReturn(false);
        when(rs.getLong("id")).thenReturn(locationId);
        when(rs.getString("longitude")).thenReturn("10.123456");
        when(rs.getString("latitude")).thenReturn("60.123456");
        when(rs.getString("address")).thenReturn("123 Test St. #@&%");
        when(rs.getString("city")).thenReturn("O'Hare City");
        when(rs.getString("country")).thenReturn("Test-Country");
        when(rs.getString("area_code")).thenReturn("12345-6789");

        return extractor.extractData(rs);
      });

      Location result = locationRepository.findLocationById(locationId);

      assertNotNull(result);
      assertEquals("123 Test St. #@&%", result.getAddress());
      assertEquals("O'Hare City", result.getCity());
      assertEquals("Test-Country", result.getCountry());
      assertEquals("12345-6789", result.getAreaCode());
    }

    @Test
    @DisplayName("Test save with special GPS coordinates format")
    void save_specialGpsFormat() throws RepositoryException {
      // Create a location with special GPS format
      Location locationWithSpecialGps = new Location(
          null,
          "10°30'15\"N",  // Degrees, minutes, seconds format
          "60°45'30\"E",
          "123 Test Street",
          "Test City",
          "Test Country",
          "12345"
      );

      // Mock the template.update method
      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenAnswer(invocation -> {
            PreparedStatementCreator creator = invocation.getArgument(0);
            KeyHolder keyHolder = invocation.getArgument(1);

            Connection mockConn = mock(Connection.class);
            PreparedStatement mockPs = mock(PreparedStatement.class);
            when(mockConn.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
                .thenReturn(mockPs);

            creator.createPreparedStatement(mockConn);

            // Verify special GPS formats are set
            verify(mockPs).setString(1, "10°30'15\"N");
            verify(mockPs).setString(2, "60°45'30\"E");

            ((GeneratedKeyHolder) keyHolder).getKeyList().add(java.util.Map.of("", 999L));
            return 1;
          });

      Long result = locationRepository.save(locationWithSpecialGps);

      assertNotNull(result);
      assertEquals(999L, result);
    }

    @Test
    @DisplayName("Test save with null KeyHolder key")
    void save_nullKeyHolderKey() throws RepositoryException {
      // Mock the template.update method to return a null key
      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
          .thenAnswer(invocation -> {
            // Return success but don't set any key
            return 1;
          });

      // The repository wraps the NullPointerException in a RepositoryException
      RepositoryException exception = assertThrows(RepositoryException.class, () -> {
        locationRepository.save(testLocation);
      });

      // Verify the cause message contains details about the null key
      String errorMessage = exception.getMessage();
      assertTrue(errorMessage.contains("Cannot invoke") &&
              errorMessage.contains("getKey()") &&
              errorMessage.contains("null"),
          "Exception should mention null key: " + errorMessage);
    }
  }
}
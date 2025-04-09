package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.persistence.repository.LocationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class LocationRepositoryTest {

  @Mock
  private JdbcTemplate template;

  @InjectMocks
  private LocationRepository locationRepository;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void findLocationById_Success() {
    Long id = 1L;
    Map<String, Object> locationMap = new HashMap<>();
    locationMap.put("longitude", "10.123456");
    locationMap.put("latitude", "60.123456");
    List<Map<String, Object>> result = new ArrayList<>();
    result.add(locationMap);

    when(template.queryForList(eq("SELECT * FROM location WHERE id = ?"), eq(id)))
            .thenReturn(result);

    Location location = locationRepository.findLocationById(id);

    assertNotNull(location);
    assertEquals(id, location.getId());
    assertEquals("10.123456", location.getLongitude());
    assertEquals("60.123456", location.getLatitude());
  }

  @Test
  void findLocationById_EmptyResult() {
    Long id = 999L;
    List<Map<String, Object>> emptyResult = new ArrayList<>();

    when(template.queryForList(eq("SELECT * FROM location WHERE id = ?"), eq(id)))
            .thenReturn(emptyResult);

    Location location = locationRepository.findLocationById(id);

    assertNull(location);
  }

  @Test
  void findLocationById_Exception() {
    Long id = 1L;
    when(template.queryForList(eq("SELECT * FROM location WHERE id = ?"), eq(id)))
            .thenThrow(new RuntimeException("Database error"));

    Location location = locationRepository.findLocationById(id);

    assertNull(location);
  }
}

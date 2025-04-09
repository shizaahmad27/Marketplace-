package no.ntnu.aganBackend.persistence.repository.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
public class AdminItemRepositoryTest {

  @Mock
  private JdbcTemplate template;

  @InjectMocks
  private AdminItemRepository repository;

  /**
   * Test that passing a null ID throws an IllegalArgumentException.
   */
  @Test
  public void testDeleteItemById_NullId() {
    IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
      repository.deleteItemById(null);
    });
    assertEquals("Item ID cannot be null", thrown.getMessage());
  }

  /**
   * Test that when no rows are affected, the method returns false.
   */
  @Test
  public void testDeleteItemById_NotFound() {
    Long itemId = 1L;
    String sql = "DELETE FROM items WHERE id = ?";

    // Simulate that no record has been deleted
    when(template.update(sql, itemId)).thenReturn(0);

    Boolean result = repository.deleteItemById(itemId);

    assertFalse(result, "Expected false when no rows are affected");
  }

  /**
   * Test successful deletion returning true.
   */
  @Test
  public void testDeleteItemById_Success() {
    Long itemId = 1L;
    String sql = "DELETE FROM items WHERE id = ?";

    // Simulate a successful deletion (one row affected)
    when(template.update(sql, itemId)).thenReturn(1);

    Boolean result = repository.deleteItemById(itemId);

    assertTrue(result, "Expected true when deletion is successful");
  }

  /**
   * Test the case where a DataIntegrityViolationException is thrown.
   */
  @Test
  public void testDeleteItemById_DataIntegrityViolationException() {
    Long itemId = 1L;
    String sql = "DELETE FROM items WHERE id = ?";
    DataIntegrityViolationException exception =
            new DataIntegrityViolationException("Dependent records exist");

    when(template.update(sql, itemId)).thenThrow(exception);

    DataIntegrityViolationException thrown = assertThrows(DataIntegrityViolationException.class, () -> {
      repository.deleteItemById(itemId);
    });
    assertTrue(thrown.getMessage().contains("Dependent records exist"),
            "Expected exception message to mention dependent records");
  }

  /**
   * Test the case where a generic DataAccessException is thrown.
   */
  @Test
  public void testDeleteItemById_DataAccessException() {
    Long itemId = 1L;
    String sql = "DELETE FROM items WHERE id = ?";
    DataAccessException exception = new DataAccessException("Generic database error") {};

    when(template.update(sql, itemId)).thenThrow(exception);

    DataAccessException thrown = assertThrows(DataAccessException.class, () -> {
      repository.deleteItemById(itemId);
    });
    assertTrue(thrown.getMessage().contains("Generic database error"),
            "Expected exception message to mention generic database error");
  }
}


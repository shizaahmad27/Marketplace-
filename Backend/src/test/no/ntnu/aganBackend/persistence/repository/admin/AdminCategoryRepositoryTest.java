package no.ntnu.aganBackend.persistence.repository.admin;

import no.ntnu.aganBackend.model.entity.content.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.Mockito.*;

import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminCategoryRepositoryTest {

  @Mock
  private JdbcTemplate jdbcTemplate;

  @InjectMocks
  private AdminCategoryRepository repository;

  private Category testCategory;

  @BeforeEach
  void setUp() {
      testCategory = new Category();
      testCategory.setId(1L);
      testCategory.setName("Test Category");
      testCategory.setDescription("Test Description");
  }

  @Test
  void deleteCategoryById_Success() {
      when(jdbcTemplate.update(anyString(), eq(1L))).thenReturn(1);

      Boolean result = repository.deleteCategoryById(1L);

      assertTrue(result);
      verify(jdbcTemplate).update("DELETE FROM categories WHERE id = ?", 1L);
  }

  @Test
  void deleteCategoryById_NotFound() {
      when(jdbcTemplate.update(anyString(), eq(1L))).thenReturn(0);

      Boolean result = repository.deleteCategoryById(1L);

      assertFalse(result);
      verify(jdbcTemplate).update("DELETE FROM categories WHERE id = ?", 1L);
  }

  @Test
  void deleteCategoryById_NullId() {
      assertThrows(IllegalArgumentException.class, () -> repository.deleteCategoryById(null));
  }

  @Test
  void deleteCategoryById_DataIntegrityViolation() {
      when(jdbcTemplate.update(anyString(), eq(1L)))
              .thenThrow(new DataIntegrityViolationException("Cannot delete category with items"));

      assertThrows(DataIntegrityViolationException.class, () -> repository.deleteCategoryById(1L));
  }

  @Test
  void editNameById_Success() {
      when(jdbcTemplate.update(anyString(), eq("New Name"), eq(1L))).thenReturn(1);

      Boolean result = repository.editNameById(1L, "New Name");

      assertTrue(result);
      verify(jdbcTemplate).update("UPDATE categories SET name = ? WHERE id = ?", "New Name", 1L);
  }

  @Test
  void editNameById_NotFound() {
      when(jdbcTemplate.update(anyString(), eq("New Name"), eq(1L))).thenReturn(0);

      Boolean result = repository.editNameById(1L, "New Name");

      assertFalse(result);
  }

  @Test
  void editNameById_NullId() {
      assertThrows(IllegalArgumentException.class, () -> repository.editNameById(null, "New Name"));
  }

  @Test
  void editNameById_NullName() {
      assertThrows(IllegalArgumentException.class, () -> repository.editNameById(1L, null));
  }

  @Test
  void editDescriptionById_Success() {
      when(jdbcTemplate.update(anyString(), eq("New Description"), eq(1L))).thenReturn(1);

      Boolean result = repository.editDescriptionById(1L, "New Description");

      assertTrue(result);
      verify(jdbcTemplate).update("UPDATE categories SET description = ? WHERE id = ?", "New Description", 1L);
  }

  @Test
  void editDescriptionById_NotFound() {
      when(jdbcTemplate.update(anyString(), eq("New Description"), eq(1L))).thenReturn(0);

      Boolean result = repository.editDescriptionById(1L, "New Description");

      assertFalse(result);
  }

  @Test
  void editDescriptionById_NullId() {
      assertThrows(IllegalArgumentException.class, () -> repository.editDescriptionById(null, "New Description"));
  }

  @Test
  public void testSaveCategory_Positive() {
    // Arrange: Create a valid Category object.
    Category validCategory = new Category();
    validCategory.setName("Test Category");
    validCategory.setDescription("Test Description");

    // Expected new ID to be returned.
    Long expectedNewId = 1L;

    // Simulate the JdbcTemplate update call to populate the KeyHolder.
    doAnswer(invocation -> {
      // The second argument is the KeyHolder.
      KeyHolder keyHolder = invocation.getArgument(1);
      // Create a map representing the generated key.
      Map<String, Object> keys = Collections.singletonMap("GENERATED_KEY", expectedNewId);
      // Populate the keyHolder's list (GeneratedKeyHolder uses the first entry).
      ((GeneratedKeyHolder) keyHolder).getKeyList().add(keys);
      // Return 1 to indicate one row was affected.
      return 1;
    }).when(jdbcTemplate).update(any(), any(KeyHolder.class));

    // Act: Call the saveCategory method.
    Long newId = repository.saveCategory(validCategory);

    // Assert: Verify that the returned ID matches the expected new ID.
    assertEquals(expectedNewId, newId, "The new category ID should match the expected value.");
  }
  @Test
  void saveCategory_NullCategory() {
      assertThrows(IllegalArgumentException.class, () -> repository.saveCategory(null));
  }

  @Test
  void saveCategory_NullName() {
      testCategory.setName(null);
      assertThrows(IllegalArgumentException.class, () -> repository.saveCategory(testCategory));
  }

  @Test
  void saveCategory_DataIntegrityViolation() {
      when(jdbcTemplate.update(any(), any(KeyHolder.class)))
              .thenThrow(new DataIntegrityViolationException("Duplicate category name"));

      assertThrows(DataIntegrityViolationException.class, () -> repository.saveCategory(testCategory));
  }

  @Test
  public void testSaveCategory_PreparedStatementCreator() throws SQLException {
    // Arrange: Create a valid Category object.
    Category validCategory = new Category();
    validCategory.setName("Test Category");
    validCategory.setDescription("Test Description");

    String expectedSql = "INSERT INTO categories (name, description) VALUES (?, ?);";
    Long expectedNewId = 1L;

    // Mocks for Connection and PreparedStatement.
    Connection mockConnection = org.mockito.Mockito.mock(Connection.class);
    PreparedStatement mockPreparedStatement = org.mockito.Mockito.mock(PreparedStatement.class);

    // When prepareStatement is called on the connection, return the mocked PreparedStatement.
    when(mockConnection.prepareStatement(expectedSql, Statement.RETURN_GENERATED_KEYS))
            .thenReturn(mockPreparedStatement);

    // Capture the lambda (PreparedStatementCreator) passed to update().
    ArgumentCaptor<PreparedStatementCreator> pscCaptor = ArgumentCaptor.forClass(PreparedStatementCreator.class);

    // Stub the update method to simulate the generated key.
    doAnswer(invocation -> {
      KeyHolder keyHolder = invocation.getArgument(1);
      Map<String, Object> keys = Collections.singletonMap("GENERATED_KEY", expectedNewId);
      ((GeneratedKeyHolder) keyHolder).getKeyList().add(keys);
      return 1;
    }).when(jdbcTemplate).update(pscCaptor.capture(), any(KeyHolder.class));

    // Act: Call saveCategory.
    Long newId = repository.saveCategory(validCategory);
    assertNotNull(newId);

    // Now verify the lambda's behavior:
    PreparedStatementCreator creator = pscCaptor.getValue();
    assertNotNull(creator, "The PreparedStatementCreator should not be null.");

    // Invoke the captured lambda with the mocked connection.
    PreparedStatement createdPS = creator.createPreparedStatement(mockConnection);

    // Verify that the correct SQL was used in creating the PreparedStatement.
    verify(mockConnection).prepareStatement(expectedSql, Statement.RETURN_GENERATED_KEYS);
    // Verify that the parameters were correctly set.
    verify(mockPreparedStatement).setString(1, validCategory.getName());
    verify(mockPreparedStatement).setString(2, validCategory.getDescription());
  }


  @Test
  public void testEditNameById_DataIntegrityViolationException() {
    // Arrange
    Long categoryId = 1L;
    String newName = "UpdatedName";
    // This is the SQL used in editNameById.
    String sql = "UPDATE categories SET name = ? WHERE id = ?";

    // Create an exception to simulate a constraint violation.
    DataIntegrityViolationException exception =
            new DataIntegrityViolationException("Constraint violation occurred");

    // Stub the JdbcTemplate to throw the DataIntegrityViolationException.
    when(jdbcTemplate.update(sql, newName, categoryId)).thenThrow(exception);

    // Act & Assert: Verify that calling editNameById propagates the DataIntegrityViolationException.
    DataIntegrityViolationException thrownException =
            assertThrows(DataIntegrityViolationException.class, () -> {
              repository.editNameById(categoryId, newName);
            });
    assertTrue(thrownException.getMessage().contains("Constraint violation"),
            "Exception message should indicate constraint violation");
  }

  @Test
  public void testEditDescriptionById_DataAccessException() {
    // Arrange
    Long categoryId = 1L;
    String newDescription = "UpdatedDescription";
    // This is the SQL used in editDescriptionById.
    String sql = "UPDATE categories SET description = ? WHERE id = ?";

    // Create a generic DataAccessException (anonymous subclass) to simulate a database error.
    DataAccessException exception = new DataAccessException("Database error occurred") {};

    // Stub the JdbcTemplate to throw the DataAccessException.
    when(jdbcTemplate.update(sql, newDescription, categoryId)).thenThrow(exception);

    // Act & Assert: Verify that calling editDescriptionById propagates the DataAccessException.
    DataAccessException thrownException =
            assertThrows(DataAccessException.class, () -> {
              repository.editDescriptionById(categoryId, newDescription);
            });
    assertTrue(thrownException.getMessage().contains("Database error"),
            "Exception message should indicate a database error");
  }
  @Test
  public void testDeleteCategoryById_DataAccessException() {
    // Arrange
    Long categoryId = 1L;
    String sql = "DELETE FROM categories WHERE id = ?";
    // Create a generic DataAccessException (anonymous subclass) to simulate a database error.
    DataAccessException exception = new DataAccessException("Database error occurred") {};

    // Stub the JdbcTemplate to throw the DataAccessException when the delete SQL is executed.
    when(jdbcTemplate.update(sql, categoryId)).thenThrow(exception);

    // Act & Assert: Verify that deleteCategoryById propagates the DataAccessException.
    DataAccessException thrownException = assertThrows(DataAccessException.class, () -> {
      repository.deleteCategoryById(categoryId);
    });
    assertTrue(thrownException.getMessage().contains("Database error occurred"),
            "Exception message should indicate a generic data access error");
  }
}
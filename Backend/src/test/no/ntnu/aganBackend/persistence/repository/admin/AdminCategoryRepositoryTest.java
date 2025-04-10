package no.ntnu.aganBackend.persistence.repository.admin;

import no.ntnu.aganBackend.model.entity.content.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminCategoryRepository Tests")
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

  @Nested
  @DisplayName("Delete Category Tests")
  class DeleteCategoryTests {
    @Test
    @DisplayName("Positive: delete Category By ID - Success")
    void deleteCategoryById_Success() {
        when(jdbcTemplate.update(anyString(), eq(1L))).thenReturn(1);

        Boolean result = repository.deleteCategoryById(1L);

        assertTrue(result);
        verify(jdbcTemplate).update("DELETE FROM categories WHERE id = ?", 1L);
    }

    @Test
    @DisplayName("Negative: delete Category By ID - Not Found")
    void deleteCategoryById_NotFound() {
        when(jdbcTemplate.update(anyString(), eq(1L))).thenReturn(0);

        Boolean result = repository.deleteCategoryById(1L);

        assertFalse(result);
        verify(jdbcTemplate).update("DELETE FROM categories WHERE id = ?", 1L);
    }

    @Test
    @DisplayName("Negative: delete Category By ID - Null ID")
    void deleteCategoryById_NullId() {
        assertThrows(IllegalArgumentException.class, () -> repository.deleteCategoryById(null));
    }

    @Test
    @DisplayName("Negative: delete Category By ID - Data Integrity Violation")
    void deleteCategoryById_DataIntegrityViolation() {
        when(jdbcTemplate.update(anyString(), eq(1L)))
                .thenThrow(new DataIntegrityViolationException("Cannot delete category with items"));

        assertThrows(DataIntegrityViolationException.class, () -> repository.deleteCategoryById(1L));
    }

    @Test
    @DisplayName("Negative: delete Category By ID - Data Access Exception")
    public void testDeleteCategoryById_DataAccessException() {
      Long categoryId = 1L;
      String sql = "DELETE FROM categories WHERE id = ?";
      DataAccessException exception = new DataAccessException("Database error occurred") {};

      when(jdbcTemplate.update(sql, categoryId)).thenThrow(exception);

      DataAccessException thrownException = assertThrows(DataAccessException.class, () -> {
        repository.deleteCategoryById(categoryId);
      });
      assertTrue(thrownException.getMessage().contains("Database error occurred"),
              "Exception message should indicate a generic data access error");
    }
  }

  @Nested
  @DisplayName("Edit Category Name Tests")
  class EditNameTests {
    @Test
    @DisplayName("Positive: edit Name By ID - Success")
    void editNameById_Success() {
        when(jdbcTemplate.update(anyString(), eq("New Name"), eq(1L))).thenReturn(1);

        Boolean result = repository.editNameById(1L, "New Name");

        assertTrue(result);
        verify(jdbcTemplate).update("UPDATE categories SET name = ? WHERE id = ?", "New Name", 1L);
    }

    @Test
    @DisplayName("Negative: edit Name By ID - Not Found")
    void editNameById_NotFound() {
        when(jdbcTemplate.update(anyString(), eq("New Name"), eq(1L))).thenReturn(0);

        Boolean result = repository.editNameById(1L, "New Name");

        assertFalse(result);
    }

    @Test
    @DisplayName("Negative: edit Name By ID - Null ID")
    void editNameById_NullId() {
        assertThrows(IllegalArgumentException.class, () -> repository.editNameById(null, "New Name"));
    }

    @Test
    @DisplayName("Negative: edit Name By ID - Null Name")
    void editNameById_NullName() {
        assertThrows(IllegalArgumentException.class, () -> repository.editNameById(1L, null));
    }

    @Test
    @DisplayName("Negative: edit Name By ID - Data Integrity Violation")
    public void testEditNameById_DataIntegrityViolationException() {
      Long categoryId = 1L;
      String newName = "UpdatedName";
      String sql = "UPDATE categories SET name = ? WHERE id = ?";

      DataIntegrityViolationException exception =
              new DataIntegrityViolationException("Constraint violation occurred");

      when(jdbcTemplate.update(sql, newName, categoryId)).thenThrow(exception);

      DataIntegrityViolationException thrownException =
              assertThrows(DataIntegrityViolationException.class, () -> {
                repository.editNameById(categoryId, newName);
              });
      assertTrue(thrownException.getMessage().contains("Constraint violation"),
              "Exception message should indicate constraint violation");
    }
  }

  @Nested
  @DisplayName("Edit Category Description Tests")
  class EditDescriptionTests {
    @Test
    @DisplayName("Positive: edit Description By ID - Success")
    void editDescriptionById_Success() {
        when(jdbcTemplate.update(anyString(), eq("New Description"), eq(1L))).thenReturn(1);

        Boolean result = repository.editDescriptionById(1L, "New Description");

        assertTrue(result);
        verify(jdbcTemplate).update("UPDATE categories SET description = ? WHERE id = ?", "New Description", 1L);
    }

    @Test
    @DisplayName("Negative: edit description By ID - Not Found")
    void editDescriptionById_NotFound() {
        when(jdbcTemplate.update(anyString(), eq("New Description"), eq(1L))).thenReturn(0);

        Boolean result = repository.editDescriptionById(1L, "New Description");

        assertFalse(result);
    }

    @Test
    @DisplayName("Negative: edit description By ID - Null ID")
    void editDescriptionById_NullId() {
        assertThrows(IllegalArgumentException.class, () -> repository.editDescriptionById(null, "New Description"));
    }

    @Test
    @DisplayName("Negative: edit Description By ID - Data Access Exception")
    public void testEditDescriptionById_DataAccessException() {
      Long categoryId = 1L;
      String newDescription = "UpdatedDescription";
      String sql = "UPDATE categories SET description = ? WHERE id = ?";

      DataAccessException exception = new DataAccessException("Database error occurred") {};

      when(jdbcTemplate.update(sql, newDescription, categoryId)).thenThrow(exception);

      DataAccessException thrownException =
              assertThrows(DataAccessException.class, () -> {
                repository.editDescriptionById(categoryId, newDescription);
              });
      assertTrue(thrownException.getMessage().contains("Database error"),
              "Exception message should indicate a database error");
    }
  }

  @Nested
  @DisplayName("Save Category Tests")
  class SaveCategoryTests {
    @Test
    @DisplayName("Positive: save category saves category and returns new ID")
    public void testSaveCategory_Positive() {
      Category validCategory = new Category();
      validCategory.setName("Test Category");
      validCategory.setDescription("Test Description");

      Long expectedNewId = 1L;

      doAnswer(invocation -> {
        KeyHolder keyHolder = invocation.getArgument(1);
        Map<String, Object> keys = Collections.singletonMap("GENERATED_KEY", expectedNewId);
        ((GeneratedKeyHolder) keyHolder).getKeyList().add(keys);
        return 1;
      }).when(jdbcTemplate).update(any(), any(KeyHolder.class));

      Long newId = repository.saveCategory(validCategory);

      assertEquals(expectedNewId, newId, "The new category ID should match the expected value.");
    }

    @Test
    @DisplayName("Negative: save category - Null Category")
    void saveCategory_NullCategory() {
        assertThrows(IllegalArgumentException.class, () -> repository.saveCategory(null));
    }

    @Test
    @DisplayName("Negative: save category - Empty Name")
    void saveCategory_NullName() {
        testCategory.setName(null);
        assertThrows(IllegalArgumentException.class, () -> repository.saveCategory(testCategory));
    }

    @Test
    @DisplayName("Negative: save category - Duplicate Name")
    void saveCategory_DataIntegrityViolation() {
        when(jdbcTemplate.update(any(), any(KeyHolder.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate category name"));

        assertThrows(DataIntegrityViolationException.class, () -> repository.saveCategory(testCategory));
    }

    @Test
    @DisplayName("Negative: save category - PreparedStatementCreator validation")
    public void testSaveCategory_PreparedStatementCreator() throws SQLException {
      Category validCategory = new Category();
      validCategory.setName("Test Category");
      validCategory.setDescription("Test Description");

      String expectedSql = "INSERT INTO categories (name, description) VALUES (?, ?);";
      Long expectedNewId = 1L;

      Connection mockConnection = org.mockito.Mockito.mock(Connection.class);
      PreparedStatement mockPreparedStatement = org.mockito.Mockito.mock(PreparedStatement.class);

      when(mockConnection.prepareStatement(expectedSql, Statement.RETURN_GENERATED_KEYS))
              .thenReturn(mockPreparedStatement);

      ArgumentCaptor<PreparedStatementCreator> pscCaptor = ArgumentCaptor.forClass(PreparedStatementCreator.class);

      doAnswer(invocation -> {
        KeyHolder keyHolder = invocation.getArgument(1);
        Map<String, Object> keys = Collections.singletonMap("GENERATED_KEY", expectedNewId);
        ((GeneratedKeyHolder) keyHolder).getKeyList().add(keys);
        return 1;
      }).when(jdbcTemplate).update(pscCaptor.capture(), any(KeyHolder.class));

      Long newId = repository.saveCategory(validCategory);
      assertNotNull(newId);

      PreparedStatementCreator creator = pscCaptor.getValue();
      assertNotNull(creator, "The PreparedStatementCreator should not be null.");

      PreparedStatement createdPS = creator.createPreparedStatement(mockConnection);

      verify(mockConnection).prepareStatement(expectedSql, Statement.RETURN_GENERATED_KEYS);
      verify(mockPreparedStatement).setString(1, validCategory.getName());
      verify(mockPreparedStatement).setString(2, validCategory.getDescription());
    }
  }
}
package no.ntnu.aganBackend.persistence.repository.admin;

import no.ntnu.aganBackend.model.entity.content.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.Mockito.*;
import org.springframework.jdbc.support.KeyHolder;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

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
void saveCategory_Success() {
    // Create a simple mock that returns 1L as the key
    doAnswer(invocation -> {
        // Get the KeyHolder from the arguments
        KeyHolder keyHolder = invocation.getArgument(1);

        // Use reflection to access the KeyHolder methods
        // without relying on internal field names
        when(keyHolder.getKey()).thenReturn(1L);

        return 1; // Return 1 row affected
    }).when(jdbcTemplate).update(any(), any(KeyHolder.class));

    Long result = repository.saveCategory(testCategory);

    assertEquals(1L, result);
    verify(jdbcTemplate).update(any(), any(KeyHolder.class));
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
      // No need to check for PreparedStatementCreator directly - use any() instead
      when(jdbcTemplate.update(any(), any(KeyHolder.class)))
              .thenThrow(new DataIntegrityViolationException("Duplicate category name"));

      assertThrows(DataIntegrityViolationException.class, () -> repository.saveCategory(testCategory));
  }
}
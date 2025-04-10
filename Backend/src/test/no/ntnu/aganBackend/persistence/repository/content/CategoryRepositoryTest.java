package no.ntnu.aganBackend.persistence.repository.content;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.content.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
public class CategoryRepositoryTest {

  @InjectMocks
  private CategoryRepository repository;

  @Mock
  private JdbcTemplate template;

  @Nested
  @DisplayName("findCategoryById Tests")
  class FindCategoryByIdTests {

    @Test
    @DisplayName("Should throw IllegalArgumentException when Category ID is null")
    public void testFindCategoryById_NullId() {
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
          () -> repository.findCategoryById(null));
      assertEquals("Category ID cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should return null when category is not found")
    public void testFindCategoryById_NotFound() {
      Long id = 5L;
      String sql = "SELECT * FROM categories WHERE id = ?";
      // Using LinkedList so that getFirst() works in the implementation.
      List<Map<String, Object>> emptyList = new LinkedList<>();
      when(template.queryForList(eq(sql), eq(id))).thenReturn(emptyList);

      Category cat = repository.findCategoryById(id);
      assertNull(cat);
    }

    @Test
    @DisplayName("Should successfully return category when found")
    public void testFindCategoryById_Success() {
      Long id = 5L;
      String sql = "SELECT * FROM categories WHERE id = ?";
      Map<String, Object> row = new HashMap<>();
      row.put("name", "Books");
      row.put("description", "All about books");
      LinkedList<Map<String, Object>> result = new LinkedList<>();
      result.add(row);

      when(template.queryForList(eq(sql), eq(id))).thenReturn(result);

      Category cat = repository.findCategoryById(id);
      assertNotNull(cat);
      assertEquals(id, cat.getId());
      assertEquals("Books", cat.getName());
      assertEquals("All about books", cat.getDescription());
    }

    @Test
    @DisplayName("Should throw DataAccessException when DB error occurs")
    public void testFindCategoryById_DataAccessException() {
      Long id = 10L;
      String sql = "SELECT * FROM categories WHERE id = ?";
      when(template.queryForList(eq(sql), eq(id)))
          .thenThrow(new DataAccessException("DB error") {
          });
      DataAccessException ex = assertThrows(DataAccessException.class,
          () -> repository.findCategoryById(id));
      assertTrue(ex.getMessage().contains("DB error"));
    }
  }


  @Nested
  @DisplayName("findAllCategories Tests")
  class FindAllCategoriesTests {

    @Test
    @DisplayName("Should return all categories successfully")
    public void testFindAllCategories_Success() {
      String sql = "SELECT * FROM categories";
      Map<String, Object> row1 = new HashMap<>();
      row1.put("id", "1");
      row1.put("name", "Electronics");
      row1.put("description", "All electronic devices");

      Map<String, Object> row2 = new HashMap<>();
      row2.put("id", 2); // as Integer
      row2.put("name", "Clothing");
      row2.put("description", "Fashion wear");

      List<Map<String, Object>> result = new ArrayList<>();
      result.add(row1);
      result.add(row2);

      when(template.queryForList(eq(sql))).thenReturn(result);

      List<Category> categories = repository.findAllCategories();
      assertEquals(2, categories.size());

      Category cat1 = categories.get(0);
      assertEquals(1L, cat1.getId());
      assertEquals("Electronics", cat1.getName());
      assertEquals("All electronic devices", cat1.getDescription());

      Category cat2 = categories.get(1);
      assertEquals(2L, cat2.getId());
      assertEquals("Clothing", cat2.getName());
      assertEquals("Fashion wear", cat2.getDescription());
    }

    @Test
    @DisplayName("Should throw DataAccessException when query error occurs")
    public void testFindAllCategories_DataAccessException() {
      String sql = "SELECT * FROM categories";
      when(template.queryForList(eq(sql)))
          .thenThrow(new DataAccessException("Query error") {
          });
      DataAccessException ex = assertThrows(DataAccessException.class,
          () -> repository.findAllCategories());
      assertTrue(ex.getMessage().contains("Query error"));
    }
  }


  @Nested
  @DisplayName("addCategory Tests")
  class AddCategoryTests {

    @Test
    @DisplayName("Should throw IllegalArgumentException when category is null")
    public void testAddCategory_NullCategory() {
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
          () -> repository.addCategory(null));
      assertEquals("Category cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when category name is null")
    public void testAddCategory_InvalidCategoryName_Null() {
      Category cat = new Category();
      cat.setDescription("A category description");
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
          () -> repository.addCategory(cat));
      assertEquals("Category name cannot be empty", ex.getMessage());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when category name is blank")
    public void testAddCategory_InvalidCategoryName_Blank() {
      Category cat = new Category();
      cat.setName("   ");
      cat.setDescription("desc");
      IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
          () -> repository.addCategory(cat));
      assertEquals("Category name cannot be empty", ex.getMessage());
    }

    @Test
    @DisplayName("Should add category successfully and return true")
    public void testAddCategory_Success() {
      Category category = new Category();
      category.setName("Toys");
      category.setDescription("All kinds of toys");

      String sql = "INSERT INTO categories (name, description, icon_name) VALUES (?, ?, ?)";

      // Use the exact SQL and parameters that the implementation will use
      when(template.update(
          eq(sql),
          eq("Toys"),
          eq("All kinds of toys"),
          eq(null)
      )).thenReturn(1);

      boolean result = repository.addCategory(category);
      assertTrue(result);
    }

    @Test
    @DisplayName("Should throw DataAccessException when insert fails")
    public void testAddCategory_DataAccessException() {
      Category category = new Category();
      category.setName("Toys");
      category.setDescription("desc");

      String sql = "INSERT INTO categories (name, description, icon_name) VALUES (?, ?, ?)";

      // Use the exact SQL and parameters that will be used
      when(template.update(
          eq(sql),
          eq("Toys"),
          eq("desc"),
          eq(null)
      )).thenThrow(new DataAccessException("Database error") {
      });

      assertThrows(DataAccessException.class, () -> repository.addCategory(category));
    }
  }

  @Nested
  @DisplayName("deleteCategoryById Tests")
  class DeleteCategoryByIdTests {

    @Test
    @DisplayName("Should successfully delete a category when update and delete operations succeed")
    public void testDeleteCategoryById_Success() {
      Long idToDelete = 7L;
      final Long replacementCategoryId = 39L; // Changed from 11L to 39L to match implementation

      String updateItemsSql = "UPDATE items SET category_id = ? WHERE category_id = ?";
      String deleteCategorySql = "DELETE FROM categories WHERE id = ?";

      when(template.update(eq(updateItemsSql), eq(replacementCategoryId),
          eq(idToDelete))).thenReturn(5);
      when(template.update(eq(deleteCategorySql), eq(idToDelete))).thenReturn(1);

      boolean result = repository.deleteCategoryById(idToDelete);
      assertTrue(result);
    }

    @Test
    @DisplayName("Should return false when category deletion is not successful")
    public void testDeleteCategoryById_NotFound() {
      Long idToDelete = 8L;
      final Long replacementCategoryId = 39L; // Changed from 11L to 39L to match implementation

      // Use exact SQL statements from the implementation
      String updateItemsSql = "UPDATE items SET category_id = ? WHERE category_id = ?";
      String deleteCategorySql = "DELETE FROM categories WHERE id = ?";

      when(template.update(eq(updateItemsSql), eq(replacementCategoryId),
          eq(idToDelete))).thenReturn(0);
      when(template.update(eq(deleteCategorySql), eq(idToDelete))).thenReturn(0);

      boolean result = repository.deleteCategoryById(idToDelete);
      assertFalse(result);
    }
  }
}

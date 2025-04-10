package no.ntnu.aganBackend.persistence.repository.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;

@ExtendWith(MockitoExtension.class)
public class CategoryRepositoryTest {

  @InjectMocks
  private CategoryRepository repository;

  @Mock
  private JdbcTemplate template;

  // ==========================================================
  // Tests for findCategoryById(Long id)
  // ==========================================================

  @Test
  public void testFindCategoryById_NullId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> repository.findCategoryById(null));
    assertEquals("Category ID cannot be null", ex.getMessage());
  }

  @Test
  public void testFindCategoryById_NotFound() {
    Long id = 5L;
    String sql = "SELECT * FROM categories WHERE id = ?";
    // Use LinkedList so we can call getFirst() on the returned list.
    List<Map<String, Object>> emptyList = new LinkedList<>();
    when(template.queryForList(eq(sql), eq(id))).thenReturn(emptyList);

    Category cat = repository.findCategoryById(id);
    assertNull(cat);
  }

  @Test
  public void testFindCategoryById_Success() {
    Long id = 5L;
    String sql = "SELECT * FROM categories WHERE id = ?";
    // Build a LinkedList as the result so that getFirst() works.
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
  public void testFindCategoryById_DataAccessException() {
    Long id = 10L;
    String sql = "SELECT * FROM categories WHERE id = ?";
    when(template.queryForList(eq(sql), eq(id)))
            .thenThrow(new DataAccessException("DB error") {});
    DataAccessException ex = assertThrows(DataAccessException.class,
            () -> repository.findCategoryById(id));
    assertTrue(ex.getMessage().contains("DB error"));
  }

  // ==========================================================
  // Tests for findAllCategories()
  // ==========================================================

  @Test
  public void testFindAllCategories_Success() {
    String sql = "SELECT * FROM categories";
    Map<String, Object> row1 = new HashMap<>();
    row1.put("id", "1"); // simulate id as String to test parsing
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
  public void testFindAllCategories_DataAccessException() {
    String sql = "SELECT * FROM categories";
    when(template.queryForList(eq(sql))).thenThrow(new DataAccessException("Query error") {});
    DataAccessException ex = assertThrows(DataAccessException.class,
            () -> repository.findAllCategories());
    assertTrue(ex.getMessage().contains("Query error"));
  }

  // ==========================================================
  // Tests for addCategory(Category)
  // ==========================================================

  @Test
  public void testAddCategory_NullCategory() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> repository.addCategory(null));
    assertEquals("Category cannot be null", ex.getMessage());
  }

  @Test
  public void testAddCategory_InvalidCategoryName_Null() {
    Category cat = new Category();
    cat.setDescription("A category description");
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> repository.addCategory(cat));
    assertEquals("Category name cannot be empty", ex.getMessage());
  }

  @Test
  public void testAddCategory_InvalidCategoryName_Blank() {
    Category cat = new Category();
    cat.setName("   ");
    cat.setDescription("desc");
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> repository.addCategory(cat));
    assertEquals("Category name cannot be empty", ex.getMessage());
  }

  @Test
  public void testAddCategory_Success() {
    Category cat = new Category();
    cat.setName("Toys");
    cat.setDescription("All kinds of toys");
    String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
    when(template.update(eq(sql), eq(cat.getName()), eq(cat.getDescription()))).thenReturn(1);
    boolean result = repository.addCategory(cat);
    assertTrue(result);
  }

  @Test
  public void testAddCategory_DataAccessException() {
    Category cat = new Category();
    cat.setName("Toys");
    cat.setDescription("desc");
    String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
    when(template.update(eq(sql), eq(cat.getName()), eq(cat.getDescription())))
            .thenThrow(new DataAccessException("Insert error") {});
    DataAccessException ex = assertThrows(DataAccessException.class,
            () -> repository.addCategory(cat));
    assertTrue(ex.getMessage().contains("Insert error"));
  }

  // ==========================================================
  // Tests for deleteCategoryById(Long)
  // ==========================================================

  @Test
  public void testDeleteCategoryById_Success() {
    Long idToDelete = 7L;
    final Long replacementCategoryId = 11L;
    String updateItemsSql = "UPDATE items SET category_id = ? WHERE category_id = ?";
    String deleteCategorySql = "DELETE FROM categories WHERE id = ?";

    when(template.update(eq(updateItemsSql), eq(replacementCategoryId), eq(idToDelete))).thenReturn(5);
    when(template.update(eq(deleteCategorySql), eq(idToDelete))).thenReturn(1);

    boolean result = repository.deleteCategoryById(idToDelete);
    assertTrue(result);
  }

  @Test
  public void testDeleteCategoryById_NotFound() {
    Long idToDelete = 8L;
    final Long replacementCategoryId = 11L;
    String updateItemsSql = "UPDATE items SET category_id = ? WHERE category_id = ?";
    String deleteCategorySql = "DELETE FROM categories WHERE id = ?";

    when(template.update(eq(updateItemsSql), eq(replacementCategoryId), eq(idToDelete))).thenReturn(0);
    when(template.update(eq(deleteCategorySql), eq(idToDelete))).thenReturn(0);

    boolean result = repository.deleteCategoryById(idToDelete);
    assertFalse(result);
  }
}

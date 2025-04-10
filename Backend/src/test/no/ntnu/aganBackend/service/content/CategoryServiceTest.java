package no.ntnu.aganBackend.service.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

  @InjectMocks
  private CategoryService categoryService;

  @Mock
  private CategoryRepository categoryRepository;

  // ------------------------------
  // getAllCategories() tests
  // ------------------------------

  @Test
  public void testGetAllCategories_Success() {
    // Arrange: create sample categories.
    Category cat1 = new Category(1L, "Electronics", "Devices & gadgets");
    Category cat2 = new Category(2L, "Books", "All kinds of books");
    List<Category> list = Arrays.asList(cat1, cat2);
    when(categoryRepository.findAllCategories()).thenReturn(list);

    // Act
    List<Category> result = categoryService.getAllCategories();

    // Assert
    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals("Electronics", result.get(0).getName());
  }

  @Test
  public void testGetAllCategories_DataAccessException() {
    // Arrange: simulate a database error.
    when(categoryRepository.findAllCategories())
            .thenThrow(new DataAccessException("DB error") {});
    // Act
    List<Category> result = categoryService.getAllCategories();
    // Assert: method returns null in case of exception.
    assertNull(result);
  }

  // ------------------------------
  // getCategoryById(Long) tests
  // ------------------------------

  @Test
  public void testGetCategoryById_Success() {
    Long id = 1L;
    Category category = new Category(id, "Electronics", "Devices & gadgets");
    when(categoryRepository.findCategoryById(id)).thenReturn(category);

    Category result = categoryService.getCategoryById(id);

    assertNotNull(result);
    assertEquals(id, result.getId());
  }

  @Test
  public void testGetCategoryById_IllegalArgumentException() {
    Long id = 1L;
    when(categoryRepository.findCategoryById(id))
            .thenThrow(new IllegalArgumentException("Invalid id"));
    Category result = categoryService.getCategoryById(id);
    assertNull(result);
  }

  @Test
  public void testGetCategoryById_DataAccessException() {
    Long id = 1L;
    when(categoryRepository.findCategoryById(id))
            .thenThrow(new DataAccessException("DB error") {});
    Category result = categoryService.getCategoryById(id);
    assertNull(result);
  }

  // ------------------------------
  // addCategory(Category) tests
  // ------------------------------

  @Test
  public void testAddCategory_Success() {
    Category category = new Category(1L, "Books", "All kinds of books");
    when(categoryRepository.addCategory(category)).thenReturn(true);

    boolean result = categoryService.addCategory(category);
    assertTrue(result);
  }

  @Test
  public void testAddCategory_IllegalArgumentException() {
    Category category = new Category(1L, "Books", "All kinds of books");
    when(categoryRepository.addCategory(category))
            .thenThrow(new IllegalArgumentException("Invalid category"));
    boolean result = categoryService.addCategory(category);
    assertFalse(result);
  }

  @Test
  public void testAddCategory_DataAccessException() {
    Category category = new Category(1L, "Books", "All kinds of books");
    when(categoryRepository.addCategory(category))
            .thenThrow(new DataAccessException("DB error") {});
    boolean result = categoryService.addCategory(category);
    assertFalse(result);
  }

  // ------------------------------
  // deleteCategory(Long) tests
  // ------------------------------

  @Test
  public void testDeleteCategory_Success() {
    Long id = 1L;
    when(categoryRepository.deleteCategoryById(id)).thenReturn(true);

    boolean result = categoryService.deleteCategory(id);
    assertTrue(result);
  }

  @Test
  public void testDeleteCategory_IllegalArgumentException() {
    Long id = 1L;
    when(categoryRepository.deleteCategoryById(id))
            .thenThrow(new IllegalArgumentException("ID cannot be null"));
    boolean result = categoryService.deleteCategory(id);
    assertFalse(result);
  }

  @Test
  public void testDeleteCategory_DataIntegrityViolationException() {
    Long id = 1L;
    when(categoryRepository.deleteCategoryById(id))
            .thenThrow(new DataIntegrityViolationException("Dependent records"));
    boolean result = categoryService.deleteCategory(id);
    assertFalse(result);
  }

  @Test
  public void testDeleteCategory_DataAccessException() {
    Long id = 1L;
    when(categoryRepository.deleteCategoryById(id))
            .thenThrow(new DataAccessException("DB error") {});
    boolean result = categoryService.deleteCategory(id);
    assertFalse(result);
  }
}

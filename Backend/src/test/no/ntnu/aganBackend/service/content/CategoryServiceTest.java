package no.ntnu.aganBackend.service.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Category Service Tests")
public class CategoryServiceTest {

  @InjectMocks
  private CategoryService categoryService;

  @Mock
  private CategoryRepository categoryRepository;

  @Nested
  @DisplayName("getAllCategories() Tests")
  class GetAllCategoriesTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should return all categories when successful")
      public void testGetAllCategories_Success() {
        Category cat1 = new Category(1L, "Electronics", "Devices & gadgets", "iconname");
        Category cat2 = new Category(2L, "Books", "All kinds of books", "icon");
        List<Category> list = Arrays.asList(cat1, cat2);
        when(categoryRepository.findAllCategories()).thenReturn(list);

        List<Category> result = categoryService.getAllCategories();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Electronics", result.get(0).getName());
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should return null when database error occurs")
      public void testGetAllCategories_DataAccessException() {
        when(categoryRepository.findAllCategories())
                .thenThrow(new DataAccessException("DB error") {});

        List<Category> result = categoryService.getAllCategories();

        assertNull(result);
      }
    }
  }

  @Nested
  @DisplayName("getCategoryById() Tests")
  class GetCategoryByIdTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should return category when ID exists")
      public void testGetCategoryById_Success() {
        Long id = 1L;
        Category category = new Category(id, "Electronics", "Devices & gadgets", "icon");
        when(categoryRepository.findCategoryById(id)).thenReturn(category);

        Category result = categoryService.getCategoryById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should return null when invalid ID is provided")
      public void testGetCategoryById_IllegalArgumentException() {
        Long id = 1L;
        when(categoryRepository.findCategoryById(id))
                .thenThrow(new IllegalArgumentException("Invalid id"));
        Category result = categoryService.getCategoryById(id);
        assertNull(result);
      }

      @Test
      @DisplayName("Should return null when database error occurs")
      public void testGetCategoryById_DataAccessException() {
        Long id = 1L;
        when(categoryRepository.findCategoryById(id))
                .thenThrow(new DataAccessException("DB error") {});
        Category result = categoryService.getCategoryById(id);
        assertNull(result);
      }
    }
  }

  @Nested
  @DisplayName("addCategory() Tests")
  class AddCategoryTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should return true when category added successfully")
      public void testAddCategory_Success() {
        Category category = new Category(1L, "Books", "All kinds of books", "icon");
        when(categoryRepository.addCategory(category)).thenReturn(true);

        boolean result = categoryService.addCategory(category);
        assertTrue(result);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should return false when invalid category provided")
      public void testAddCategory_IllegalArgumentException() {
        Category category = new Category(1L, "Books", "All kinds of books", "icon");
        when(categoryRepository.addCategory(category))
                .thenThrow(new IllegalArgumentException("Invalid category"));
        boolean result = categoryService.addCategory(category);
        assertFalse(result);
      }

      @Test
      @DisplayName("Should return false when database error occurs")
      public void testAddCategory_DataAccessException() {
        Category category = new Category(1L, "Books", "All kinds of books", "icon");
        when(categoryRepository.addCategory(category))
                .thenThrow(new DataAccessException("DB error") {});
        boolean result = categoryService.addCategory(category);
        assertFalse(result);
      }
    }
  }

  @Nested
  @DisplayName("deleteCategory() Tests")
  class DeleteCategoryTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should return true when category deleted successfully")
      public void testDeleteCategory_Success() {
        Long id = 1L;
        when(categoryRepository.deleteCategoryById(id)).thenReturn(true);

        boolean result = categoryService.deleteCategory(id);
        assertTrue(result);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should return false when invalid ID provided")
      public void testDeleteCategory_IllegalArgumentException() {
        Long id = 1L;
        when(categoryRepository.deleteCategoryById(id))
                .thenThrow(new IllegalArgumentException("ID cannot be null"));
        boolean result = categoryService.deleteCategory(id);
        assertFalse(result);
      }

      @Test
      @DisplayName("Should return false when category has dependent records")
      public void testDeleteCategory_DataIntegrityViolationException() {
        Long id = 1L;
        when(categoryRepository.deleteCategoryById(id))
                .thenThrow(new DataIntegrityViolationException("Dependent records"));
        boolean result = categoryService.deleteCategory(id);
        assertFalse(result);
      }

      @Test
      @DisplayName("Should return false when database error occurs")
      public void testDeleteCategory_DataAccessException() {
        Long id = 1L;
        when(categoryRepository.deleteCategoryById(id))
                .thenThrow(new DataAccessException("DB error") {});
        boolean result = categoryService.deleteCategory(id);
        assertFalse(result);
      }
    }
  }
}
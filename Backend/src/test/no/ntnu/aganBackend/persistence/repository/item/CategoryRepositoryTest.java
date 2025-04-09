package no.ntnu.aganBackend.persistence.repository.item;

import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.persistence.repository.CategoryRepository;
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

class CategoryRepositoryTest {

  @Mock
  private JdbcTemplate template;

  @InjectMocks
  private CategoryRepository categoryRepository;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void findCategoryById_Success() {
    Long id = 1L;
    Map<String, Object> categoryMap = new HashMap<>();
    categoryMap.put("name", "Test Category");
    categoryMap.put("description", "Test Description");
    List<Map<String, Object>> result = new ArrayList<>();
    result.add(categoryMap);

    when(template.queryForList(eq("SELECT * FROM categories WHERE id = ?; "), eq(id)))
            .thenReturn(result);

    Category category = categoryRepository.findCategoryById(id);

    assertNotNull(category);
    assertEquals(id, category.getId());
    assertEquals("Test Category", category.getName());
    assertEquals("Test Description", category.getDescription());
  }

  @Test
  void findCategoryById_EmptyResult() {
    Long id = 999L;
    List<Map<String, Object>> emptyResult = new ArrayList<>();

    when(template.queryForList(eq("SELECT * FROM categories WHERE id = ?; "), eq(id)))
            .thenReturn(emptyResult);

    Category category = categoryRepository.findCategoryById(id);

    assertNull(category);
  }

  @Test
  void findCategoryById_Exception() {
    Long id = 1L;
    when(template.queryForList(eq("SELECT * FROM categories WHERE id = ?; "), eq(id)))
            .thenThrow(new RuntimeException("Database error"));

    Category category = categoryRepository.findCategoryById(id);

    assertNull(category);
  }
}

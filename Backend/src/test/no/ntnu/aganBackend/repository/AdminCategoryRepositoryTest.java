package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.repository.admin.AdminCategoryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

/**
 * The type Admin category repository test.
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class AdminCategoryRepositoryTest {
  @Autowired
  private AdminCategoryRepository adminCategoryRepository;
  /**
   * The Category.
   */
  Category category = new Category(null, "clothes", "description");

  @BeforeEach
  void setUp() {
    category.setId(adminCategoryRepository.saveCategory(category));
  }

  @AfterEach
  void tearDown() {
    adminCategoryRepository.deleteCategoryById(category.getId());
  }

  /**
   * Save category should return an id.
   */
@Test
void saveCategoryShouldReturnId() {
    Category newCategory = new Category(null, "electronics", "Electronic devices");
    Long categoryId = adminCategoryRepository.saveCategory(newCategory);
    assertNotNull(categoryId);
}

  /**
   * Edit name by id should return true.
   */
  @Test
  void editNameByIdShouldReturnTrue() {
    assertTrue(adminCategoryRepository.editNameById(category.getId(), "newName"));
  }

  /**
   * Edit description by id should return true.
   */
  @Test
  void editDescriptionByIdShouldReturnTrue() {
    assertTrue(adminCategoryRepository.editDescriptionById(category.getId(), "newDescription"));
  }

  /**
   * Delete category by id should return true.
   */
  @Test
  void deleteCategoryByIdShouldReturnTrue() {
    assertTrue(adminCategoryRepository.deleteCategoryById(category.getId()));
  }

  /**
   * Edit name by id should return false if category does not exist.
   */
  @Test
  void editNameByIdShouldReturnFalseIfCategoryDoesNotExist() {
    assertFalse(adminCategoryRepository.editNameById(999L, "newName"));
  }

  /**
   * Edit description by id should return false if category does not exist.
   */
  @Test
  void editDescriptionByIdShouldReturnFalseIfCategoryDoesNotExist() {
    assertFalse(adminCategoryRepository.editDescriptionById(999L, "newDescription"));
  }

  /**
   * Save category should return null if category is null.
   */
  @Test
  void saveCategoryShouldReturnNullIfCategoryIsNull() {
    assertNull(adminCategoryRepository.saveCategory(null));
  }

  /**
   * Delete category by id should return false if category does not exist.
   */
  @Test
  void deleteCategoryByIdShouldReturnFalseIfCategoryDoesNotExist() {
    assertFalse(adminCategoryRepository.deleteCategoryById(999L));
  }

}

package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.persistence.repository.admin.AdminCategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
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
  @Autowired
  private JdbcTemplate jdbcTemplate;
  private Category testCategory = new Category();

  @BeforeEach
  void setUp() {
    jdbcTemplate.update("DELETE FROM categories");

    Random random = new Random(); // Randomize the category name to avoid conflicts
    testCategory.setName("clothes" + random.nextInt(1000));
    testCategory.setDescription("Clothing items");
    testCategory.setId(adminCategoryRepository.saveCategory(testCategory));
  }

  @Nested
  @DisplayName("Tests for saving a new category")
  class SaveCategoryTests {
    @Test
    @DisplayName("Save category should return an id")
    void positive() {
      Category newCategory = new Category(null, "electronics", "Electronic devices");
      Long categoryId = adminCategoryRepository.saveCategory(newCategory);
      assertNotNull(categoryId);
    }

    @Test
    @DisplayName("Save category should return null if category is null")
    void negative() {
      assertNull(adminCategoryRepository.saveCategory(null));
    }
  }

  @Nested
  @DisplayName("Tests for editing a name of a category")
  class EditNameByIdTests {
    @Test
    @DisplayName("Edit name by id should return true")
    void positive() {
      assertTrue(adminCategoryRepository.editNameById(testCategory.getId(), "newName"));
    }

    @Test
    @DisplayName("Edit name by id should return false if category does not exist")
    void negative() {
      assertFalse(adminCategoryRepository.editNameById(999L, "newName"));
    }
  }

  @Nested
  @DisplayName("Tests for editing a description of a category")
  class EditDescriptionByIdTests {
    @Test
    @DisplayName("Edit description by id should return true")
    void positive() {
      assertTrue(
          adminCategoryRepository.editDescriptionById(testCategory.getId(), "newDescription"));
    }

    @Test
    @DisplayName("Edit description by id should return false if category does not exist")
    void negative() {
      assertFalse(adminCategoryRepository.editDescriptionById(999L, "newDescription"));
    }
  }

  @Nested
  @DisplayName("Tests for deleting a category")
  class DeleteCategoryByIdTests {
    @Test
    @DisplayName("Delete category by id should return true")
    void positive() {
      assertTrue(adminCategoryRepository.deleteCategoryById(testCategory.getId()));
    }

    @Test
    @DisplayName("Delete category by id should return false if category does not exist")
    void negative() {
      assertFalse(adminCategoryRepository.deleteCategoryById(999L));
    }
  }


}

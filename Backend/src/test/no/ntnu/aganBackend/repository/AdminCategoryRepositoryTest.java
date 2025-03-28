package no.ntnu.aganBackend.repository;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.repository.admin.AdminCategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class AdminCategoryRepositoryTest {
  private AdminCategoryRepository adminCategoryRepository;
  UserRepository userRepository = new UserRepository();
  Category category = new Category(null, "clothes", "description");

  @Test
  void deleteCategoryByIdShouldReturnTrue() {
    adminCategoryRepository.deleteCategoryById(1L);
  }

  @Test
  void saveCategoryShouldReturnId() {
    Long categoryId = adminCategoryRepository.saveCategory(category);
    assertNotNull(categoryId);
  }


}

package no.ntnu.aganBackend.service.content;

import jakarta.transaction.Transactional;
import java.util.List;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {
  @Autowired
  CategoryRepository categoryRepository;
  private Logger logger = LoggerFactory.getLogger(CategoryService.class);


  public List<Category> getAllCategories() {
    return categoryRepository.findAllCategories();
  }

  public Category getCategoryById(Long id) {
    return categoryRepository.findCategoryById(id);
  }
  public boolean addCategory(Category category) { return categoryRepository.addCategory(category); }

  @Transactional
  public boolean deleteCategory(Long categoryId) {
    try {
      return categoryRepository.deleteCategoryById(categoryId);
    } catch (DataIntegrityViolationException e) {
//      logger.error("Foreign key constraint violation when deleting category {}", categoryId, e);
      throw new IllegalStateException("Cannot delete category as it's referenced by other entities", e);
    }
  }
}

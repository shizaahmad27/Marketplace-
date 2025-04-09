package no.ntnu.aganBackend.service.content;

import jakarta.transaction.Transactional;
import java.util.List;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
/**
  * <h3>Category Service</h3>
 *
  * <p>Service responsible for managing category operations in the application.</p>
  *
  * <p>Provides CRUD functionality for categories, including retrieval, creation,
  * and deletion operations. Handles error conditions and database exceptions.</p>
  *
  * @see no.ntnu.aganBackend.model.entity.content.Category
  * @see no.ntnu.aganBackend.persistence.repository.content.CategoryRepository
  */
@Service
public class CategoryService {

  /**
   * Logger for tracking service operations and errors related to category management.
   */
  private Logger logger = LoggerFactory.getLogger(CategoryService.class);

  /**
   * Repository for accessing and managing category data in the database.
   */
  @Autowired
  CategoryRepository categoryRepository;

 /**
   * Retrieves all categories from the database.
   *
   * @return a list of all categories, or null if a database error occurs
   */
  public List<Category> getAllCategories() {
      try {
          return categoryRepository.findAllCategories();
      } catch (DataAccessException e) {
          logger.error("Database error when retrieving all categories: {}", e.getMessage());
          return null;
      }
  }

  /**
   * Retrieves a category by its ID.
   *
   * @param id the ID of the category to retrieve
   * @return the Category if found, or null if not found or if an error occurs
   */
  public Category getCategoryById(Long id) {
    try {
      return categoryRepository.findCategoryById(id);
    } catch (IllegalArgumentException e) {
      logger.error("Invalid parameter when retrieving category: {}", e.getMessage());
      return null;
    } catch (DataAccessException e) {
      logger.error("Database error when retrieving category with ID {}: {}", id, e.getMessage());
      return null;
    }
  }

/**
   * Adds a new category to the database.
   *
   * @param category the Category entity to be added
   * @return true if the category was successfully added, false otherwise
   */
  public boolean addCategory(Category category) {
      try {
          return categoryRepository.addCategory(category);
      } catch (IllegalArgumentException e) {
          logger.error("Invalid parameter when adding category: {}", e.getMessage());
          return false;
      } catch (DataAccessException e) {
          logger.error("Database error when adding category '{}': {}",
                  category != null ? category.getName() : "null", e.getMessage());
          return false;
      }
  }

  /**
   * Deletes a category by its ID.
   *
   * @param categoryId the ID of the category to delete
   * @return true if the category was successfully deleted, false otherwise
   */
  @Transactional
  public boolean deleteCategory(Long categoryId) {
      try {
          return categoryRepository.deleteCategoryById(categoryId);
      } catch (IllegalArgumentException e) {
          logger.error("Invalid parameter when deleting category: {}", e.getMessage());
          return false;
      } catch (DataIntegrityViolationException e) {
          logger.error("Cannot delete category with ID {}: {}", categoryId, e.getMessage());
          return false;
      } catch (DataAccessException e) {
          logger.error("Database error when deleting category with ID {}: {}", categoryId, e.getMessage());
          return false;
      }
  }
}

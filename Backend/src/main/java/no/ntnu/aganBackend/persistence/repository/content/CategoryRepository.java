package no.ntnu.aganBackend.persistence.repository.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.content.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.DataAccessException;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;

/**
   * <h3>Category Repository</h3>
   *
   * <p>A repository class responsible managing categories in the application.
   * Provides methods for retrieving, creating, and deleting categories
   * from the database.</p>

   *
   * @see no.ntnu.aganBackend.model.entity.content.Category
   * @see org.springframework.stereotype.Repository
   * @see org.springframework.jdbc.core.JdbcTemplate
   */

  @Repository
  public class CategoryRepository {

    /**
     * JdbcTemplate instance for executing SQL queries against the database.
     */
    @Autowired
    private JdbcTemplate template;

 /**
   * Finds a category in the database matching the given ID.
   *
   * @param id the ID of the Category to be found
   * @return the Category entity if found, or null if not found
   * @throws IllegalArgumentException if the provided ID is null
   * @throws DataAccessException if a database error occurs
   */
  public Category findCategoryById(Long id) {
      if (id == null) {
          RepositoryLogger.logInvalidParameter("category ID cannot be null");
          throw new IllegalArgumentException("Category ID cannot be null");
      }

      String sql = "SELECT * FROM categories WHERE id = ?";
      try {
          List<Map<String, Object>> result = template.queryForList(sql, id);

          if (result.isEmpty()) {
              RepositoryLogger.logEntityNotFound("category", id);
              return null;
          }

        return new Category(id,
                result.getFirst().get("name").toString(),
                result.getFirst().get("description").toString());
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("find category", id, e.getMessage());
          throw e;
      }
  }

  /**
   * Retrieves all categories from the database.
   *
   * @return a List of all Category entities, or an empty list if none found
   * @throws DataAccessException if a database error occurs
   */

  public List<Category> findAllCategories() {
      String sql = "SELECT * FROM categories";
      try {
          List<Map<String, Object>> result = template.queryForList(sql);
          List<Category> categories = new ArrayList<>();

          for (Map<String, Object> row : result) {
              categories.add(new Category(
                      Long.parseLong(row.get("id").toString()),
                      row.get("name").toString(),
                      row.get("description").toString()
              ));
          }

          return categories;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("find all categories", null, e.getMessage());
          throw e;
      }
  }

  /**
   * Adds a new category to the database.
   *
   * @param category the Category entity to be added
   * @return true if the category was successfully added, false otherwise
   * @throws IllegalArgumentException if the provided category is null or has invalid properties
   * @throws DataAccessException if a database error occurs
   */
  public boolean addCategory(Category category) {
      if (category == null) {
          RepositoryLogger.logInvalidParameter("category cannot be null");
          throw new IllegalArgumentException("Category cannot be null");
      }
      if (category.getName() == null || category.getName().isBlank()) {
          RepositoryLogger.logInvalidParameter("category name cannot be empty");
          throw new IllegalArgumentException("Category name cannot be empty");
      }

      String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";
      try {
          template.update(sql, category.getName(), category.getDescription());
          return true;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("add category", null, e.getMessage());
          throw e;
      }
  }
/**
   * Deletes a category from the database and reassigns its items to a default category.
   *
   * @param idToDelete the ID of the category to delete
   * @return true if the category was successfully deleted, false if the category was not found
   * @throws IllegalArgumentException if the provided ID is null
   * @throws DataAccessException if a database error occurs
   */
  public boolean deleteCategoryById(Long idToDelete) {
      if (idToDelete == null) {
          RepositoryLogger.logInvalidParameter("category ID cannot be null");
          throw new IllegalArgumentException("Category ID cannot be null");
      }

      final Long replacementCategoryId = 11L;

      try {
          String updateItemsSql = "UPDATE items SET category_id = ? WHERE category_id = ?";
          int updatedItems = template.update(updateItemsSql, replacementCategoryId, idToDelete);
          RepositoryLogger.logOperation("items moved", String.format("from category %d to %d: %d items",
                          idToDelete, replacementCategoryId, updatedItems));

          String deleteCategorySql = "DELETE FROM categories WHERE id = ?";
          int rowsAffected = template.update(deleteCategorySql, idToDelete);

          if (rowsAffected > 0) {
              RepositoryLogger.logEntityDeletion("category", idToDelete);
              return true;
          } else {
              RepositoryLogger.logEntityNotFound("category", idToDelete);
              return false;
          }
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("delete category", idToDelete, e.getMessage());
          throw e;
      }
  }
}
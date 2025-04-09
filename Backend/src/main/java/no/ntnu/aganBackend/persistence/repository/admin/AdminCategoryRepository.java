package no.ntnu.aganBackend.persistence.repository.admin;

import jakarta.validation.constraints.NotNull;
import java.sql.PreparedStatement;
import java.sql.Statement;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;


/**
 * <h3>AdminCategory Repository</h3>
 * <p>
 * A repository class for managing category actions that admin users have access to.
 *
 * @see no.ntnu.aganBackend.model.entity.content.Category
 * @see no.ntnu.aganBackend.persistence.repository.user.UserRepository
 * @see org.springframework.stereotype.Repository
 * @see org.springframework.jdbc.core.JdbcTemplate
 * @see org.springframework.jdbc.core.RowMapper
 */
@Repository
public class AdminCategoryRepository {


  /**
   * JdbcTemplate instance for executing SQL queries.
   */
  @Autowired
  private JdbcTemplate template;


  /**
   * Deletes a category from the database.
   *
   * @param id The ID of the category to be deleted.
   * @return True if the category was deleted, false otherwise.
   * @throws IllegalArgumentException        if id is null
   * @throws DataIntegrityViolationException if category has dependent records
   */
  public Boolean deleteCategoryById(Long id) {
    if (id == null) {
      RepositoryLogger.logInvalidParameter("category ID cannot be null");
      throw new IllegalArgumentException("Category ID cannot be null");
    }
      String sql = "DELETE FROM categories WHERE id = ?";
      try {
          int rowsAffected = template.update(sql, id);
          if (rowsAffected == 0) {
              RepositoryLogger.logEntityNotFound("category", id);
              return false;
          }
          RepositoryLogger.logEntityDeletion("category", id);
          return true;
      } catch (DataIntegrityViolationException e) {
          RepositoryLogger.logOperationError("delete category", id, "Category has dependent records: " + e.getMessage());
          throw e;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("delete category", id, e.getMessage());
          throw e;
      }
  }

  /**
   * Edits name of a category with a given ID.
   *
   * @param id      the ID of the category to be found.
   * @param newName the new name to be set.
   * @return true if the operation was successful, and false otherwise.
   * @throws IllegalArgumentException        if id or newName is null
   * @throws DataIntegrityViolationException if update violates constraints
   * @throws DataAccessException             for other database errors
   */
  public Boolean editNameById(Long id, String newName) {
    if (id == null) {
      RepositoryLogger.logInvalidParameter("category ID cannot be null");
      throw new IllegalArgumentException("Category ID cannot be null");
    }
    if (newName == null) {
      RepositoryLogger.logInvalidParameter("category name cannot be null");
      throw new IllegalArgumentException("Category name cannot be null");
    }

    String sql = "UPDATE categories SET name = ? WHERE id = ?";
    return applyChanges(id, newName, sql);
  }

  /**
   * Edits description of a category with a given ID.
   *
   * @param id             the ID of the category to be found.
   * @param newDescription the new description to be set.
   * @return true if the operation was successful, and false otherwise.
   * @throws IllegalArgumentException        if id is null
   * @throws DataIntegrityViolationException if update violates constraints
   * @throws DataAccessException             for other database errors
   */
  public Boolean editDescriptionById(Long id, String newDescription) {
      if (id == null) {
          RepositoryLogger.logInvalidParameter("category ID cannot be null");
          throw new IllegalArgumentException("Category ID cannot be null");
      }
      String sql = "UPDATE categories SET description = ? WHERE id = ?";
      return applyChanges(id, newDescription, sql);
  }

 @NotNull
  private Boolean applyChanges(Long id, String newValue, String sql) {
      try {
          int rowsAffected = template.update(sql, newValue, id);
          if (rowsAffected == 0) {
              RepositoryLogger.logEntityNotFound("category", id);
              return false;
          }
          RepositoryLogger.logEntityUpdate("category", id, sql.contains("name") ? "name" : "description", newValue);
          return true;
      } catch (DataIntegrityViolationException e) {
          RepositoryLogger.logOperationError("update category", id, "Constraint violation: " + e.getMessage());
          throw e;
      } catch (DataAccessException e) {
          RepositoryLogger.logOperationError("update category", id, e.getMessage());
          throw e;
      }
  }

  /**
   * Adds a new category to the database.
   *
   * @param category the Category to be saved.
   * @return the ID of the new category, or null if the operation failed.
   * @throws IllegalArgumentException        if category or required fields are null
   * @throws DataIntegrityViolationException if insert violates constraints
   * @throws DataAccessException             for other database errors
   */
  public Long saveCategory(Category category) {
    if (category == null) {
        RepositoryLogger.logInvalidParameter("category cannot be null");
        throw new IllegalArgumentException("Category cannot be null");
    }
    if (category.getName() == null) {
        RepositoryLogger.logInvalidParameter("category name cannot be null");
        throw new IllegalArgumentException("Category name cannot be null");
    }

    String sql = "INSERT INTO categories (name, description) VALUES (?, ?);";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    try {
        template.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            return ps;
        }, keyHolder);

        Long newId = keyHolder.getKey().longValue();
        RepositoryLogger.logEntityCreation("category", newId, category.getName());
        return newId;
    } catch (DataIntegrityViolationException e) {
        RepositoryLogger.logOperationError("create category", null, "Constraint violation: " + e.getMessage());
        throw e;
    } catch (DataAccessException e) {
        RepositoryLogger.logOperationError("create category", null, e.getMessage());
        throw e;
    }
}

}


package no.ntnu.aganBackend.persistence.repository.admin;

import jakarta.validation.constraints.NotNull;
import java.sql.PreparedStatement;
import java.sql.Statement;
import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * A repository class for managing category actions that admin users have access to.
 */
@Repository
public class AdminCategoryRepository {
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);


  @Autowired
  private JdbcTemplate template;
  private RowMapper<Category> categoryRowMapper = (rs, rowNum) -> new Category(
      rs.getLong("id"),
      rs.getString("name"),
      rs.getString("description")
  );

  /**
   * Deletes a category from the database.
   *
   * @param id The ID of the category to be deleted.
   * @return True if the category was deleted, false otherwise.
   */
  public Boolean deleteCategoryById(Long id) {
    String sql = "DELETE FROM categories WHERE id = ?";
    try {
      int rowsAffected = template.update(sql, id);
      if (rowsAffected == 0) {
        logger.info("No category found with id {}", id);
        return false;
      }
      logger.info("Category with id {} is deleted!", id);
      return true;
    } catch (Exception e) {
      logger.error("Could not delete category with id: {}", id);
      return false;
    }
  }

  /**
   * Edits name of a category with a given ID.
   *
   * @param id      the ID of the category to be found.
   * @param newName the new name to be set.
   * @return true if the operation was successful, and false otherwise.
   */
  public Boolean editNameById(Long id, String newName) {
    String sql = "UPDATE categories SET name = ? WHERE id = ?";
    return applyChanges(id, newName, sql);
  }

  /**
   * Edits description of a category with a given ID.
   *
   * @param id             the ID of the category to be found.
   * @param newDescription the new description to be set.
   * @return true if the operation was successful, and false otherwise.
   */
  public Boolean editDescriptionById(Long id, String newDescription) {
    String sql = "UPDATE categories SET description = ? WHERE id = ?";
    return applyChanges(id, newDescription, sql);
  }

  @NotNull
  private Boolean applyChanges(Long id, String newValue, String sql) {
    try {
      int rowsAffected = template.update(sql, newValue, id);
      if (rowsAffected == 0) {
        logger.info("No category found with id {}", id);
        return false;
      }
      logger.info("Category with id {} is updated to {}!", id, newValue);
      return true;
    } catch (Exception e) {
      logger.error("Could not update category with id: {}", id);
      return false;
    }
  }

  /**
   * Adds a new category to the database.
   *
   * @param category the Category to be saved.
   * @return a Category with a new generated id.
   */
  public Long saveCategory(Category category) {
    String sql = "INSERT INTO categories (name, description) VALUES (?, ?);";
    KeyHolder keyHolder = new GeneratedKeyHolder();
    logger.info("Saving category ");


    try {
      template.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, category.getName());
        ps.setString(2, category.getDescription());
        return ps;
      }, keyHolder);

      logger.info("Category with name {}, and description {} is saved!", category.getName(), category.getDescription());
      return keyHolder.getKey().longValue();
    } catch (Exception e) {
      logger.error("Could not save category; {}", e.getMessage());
      return null;
    }
  }

}


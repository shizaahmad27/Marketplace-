package no.ntnu.aganBackend.persistence.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.*;
import org.springframework.transaction.support.DefaultTransactionDefinition;


@Repository
public class CategoryRepository {
  private static final Logger logger = LoggerFactory.getLogger(CategoryRepository.class);
  @Autowired
  private JdbcTemplate template;

  public Category findCategoryById(Long id) {
    String sql = "SELECT * FROM categories WHERE id = ?; ";
    try {
      List<Map<String, Object>> result = template.queryForList(sql, id);

      if (result.isEmpty()) {
        logger.error("No category found with id: {}", id);
        return null;
      }

      System.out.println("Category data: " + result.getFirst());

//      logger.info("Category with id {} is retrieved!", id);
      return new Category(id,
              result.getFirst().get("name").toString(),
              result.getFirst().get("description").toString());
    } catch (Exception e) {
      logger.error("Could not find category with id: {}", id, e);
      return null;
    }
  }

  public List<Category> findAllCategories() {
    String sql = "SELECT * FROM categories;";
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
//      logger.info("All categories are retrieved!");
      return categories;
    } catch (Exception e) {
//      logger.error("Could not retrieve categories", e);
      return null;
    }
  }
  public boolean addCategory(Category category) {
    String sql = "INSERT INTO categories (name, description) VALUES (?, ?);";
    try {
      template.update(sql, category.getName(), category.getDescription());
      logger.info("Category added: {}", category.getName());
      return true;
    } catch (Exception e) {
      logger.error("Could not add category: {}", category.getName(), e);
      return false;
    }
  }

  public boolean deleteCategoryById(Long idToDelete) {
    final Long replacementCategoryId = 11L; // <-- always use this ID

    // Step 1: Reassign items to the replacement category
    String updateItemsSql = "UPDATE items SET category_id = ? WHERE category_id = ?";
    int updatedItems = template.update(updateItemsSql, replacementCategoryId, idToDelete);
    logger.info("{} items moved from category {} to category {}", updatedItems, idToDelete, replacementCategoryId);

    // Step 2: Delete the category
    String deleteCategorySql = "DELETE FROM categories WHERE id = ?";
    int rowsAffected = template.update(deleteCategorySql, idToDelete);

    if (rowsAffected > 0) {
      logger.info("Category with id {} deleted", idToDelete);
      return true;
    } else {
      logger.warn("No category found to delete with id {}", idToDelete);
      return false;
    }
  }
}
package no.ntnu.aganBackend.persistence.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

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

      logger.info("Category with id {} is retrieved!", id);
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
      logger.info("All categories are retrieved!");
      return categories;
    } catch (Exception e) {
      logger.error("Could not retrieve categories", e);
      return null;
    }
  }
}
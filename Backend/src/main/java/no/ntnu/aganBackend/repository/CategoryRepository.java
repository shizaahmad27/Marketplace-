package no.ntnu.aganBackend.repository;

import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.model.Location;
import no.ntnu.aganBackend.model.User;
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
}
package no.ntnu.aganBackend.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ItemRepository {
  private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);
  @Autowired
  private JdbcTemplate template;
  private LocationRepository locationRepository;
  private CategoryRepository categoryRepository;
  private UserRepository userRepository;



  public List<Item> getAllItems() {
    String sql = "SELECT * FROM items";

    return returnItemsByList(template.queryForList(sql));
  }



  private List<Item> returnItemsByList(List<Map<String, Object>> rows) {
    List<Item> items = new ArrayList<>();

    for (Map<String, Object> row : rows) {
      Item item = new Item(
          Long.parseLong(String.valueOf(row.get("id"))),
          String.valueOf(row.get("name")),
          String.valueOf(row.get("brief_description")),
          String.valueOf(row.get("detailed_description")),
          Double.parseDouble(String.valueOf(row.get("price"))),
//          TODO: ADD STATUS HERE
//          Status.valueOf(String.valueOf(row.get("status"))),
          categoryRepository.findCategoryById(Long.parseLong(String.valueOf(row.get("category_id")))),
          locationRepository.findLocationById(Long.parseLong(String.valueOf(row.get("location_id")))),
          userRepository.findUserById(Long.parseLong(String.valueOf(row.get("seller_id")))),
          userRepository.findUserById(Long.parseLong(String.valueOf(row.get("buyer_id")))));
        items.add(item);

    }
    return items;

  }
}
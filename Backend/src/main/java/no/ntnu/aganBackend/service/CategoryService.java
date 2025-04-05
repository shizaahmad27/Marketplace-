package no.ntnu.aganBackend.service;

import java.util.List;
import no.ntnu.aganBackend.model.Category;
import no.ntnu.aganBackend.persistence.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

  public boolean deleteCategory(Long id) { return categoryRepository.deleteCategoryById(id); }
}

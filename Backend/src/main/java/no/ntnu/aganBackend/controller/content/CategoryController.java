package no.ntnu.aganBackend.controller.content;

import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import no.ntnu.aganBackend.service.content.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import no.ntnu.aganBackend.model.entity.content.Category;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

  @Autowired
  private CategoryService categoryService;
  private static final Logger LOGGER = LoggerFactory.getLogger(CategoryController.class);


  @Operation(summary = "Get all categories in the database", description = "Gets a list of all available categories")
  @GetMapping("/all")
  public ResponseEntity<Map<String, Object>> getAllCategories() {
    try {
//      LOGGER.info("Getting all categories");
      return ResponseEntity.ok(Map.of("message", "Categories retrieved successfully",
          "categories", categoryService.getAllCategories()));
    } catch (Exception e) {
//      LOGGER.error("An error occurred while getting all categories", e);
      return ResponseEntity.badRequest().body(Map.of("message", "Failed to retrieve categories"));
    }
  }
  @Operation(summary = "Add a new category")
  @PostMapping("/add")
  public ResponseEntity<Map<String, Object>> addCategory(@RequestBody Category category) {
    if (categoryService.addCategory(category)) {
      return ResponseEntity.ok(Map.of("message", "Category added successfully"));
    } else {
      return ResponseEntity.badRequest().body(Map.of("message", "Failed to add category"));
    }
  }

  @Operation(summary = "Delete a category by ID")
  @DeleteMapping("/delete/{id}")
  public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Long id) {
    if (categoryService.deleteCategory(id)) {
      return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
    } else {
      return ResponseEntity.badRequest().body(Map.of("message", "Failed to delete category"));
    }
  }
}

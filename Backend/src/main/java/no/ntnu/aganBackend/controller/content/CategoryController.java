package no.ntnu.aganBackend.controller.content;

  import io.swagger.v3.oas.annotations.Operation;
  import io.swagger.v3.oas.annotations.responses.ApiResponse;
  import io.swagger.v3.oas.annotations.responses.ApiResponses;
  import io.swagger.v3.oas.annotations.tags.Tag;
  import java.util.Map;

  import no.ntnu.aganBackend.model.entity.content.Category;
  import no.ntnu.aganBackend.service.content.CategoryService;
  import org.slf4j.Logger;
  import org.slf4j.LoggerFactory;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.http.ResponseEntity;
  import org.springframework.web.bind.annotation.*;

  @Tag(name = "Category", description = "Endpoints for managing categories")
  @RestController
  @RequestMapping("/api/categories")
  public class CategoryController {

    @Autowired
    private CategoryService categoryService;
    private static final Logger LOGGER = LoggerFactory.getLogger(CategoryController.class);

    @Operation(summary = "Get all categories", description = "Retrieves a list of all available categories in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categories retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Error retrieving categories")
    })
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllCategories() {
      try {
        LOGGER.info("Retrieving all categories");
        return ResponseEntity.ok(Map.of("message", "Categories retrieved successfully",
            "categories", categoryService.getAllCategories()));
      } catch (Exception e) {
        LOGGER.error("Failed to retrieve categories", e);
        return ResponseEntity.badRequest().body(Map.of("message", "Failed to retrieve categories"));
      }
    }

    @Operation(summary = "Add a new category", description = "Creates a new category and adds it to the database")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Category added successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to add category")
    })
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addCategory(@RequestBody Category category) {
      LOGGER.info("Adding new category: {}", category.getName());
      if (categoryService.addCategory(category)) {
        return ResponseEntity.ok(Map.of("message", "Category added successfully"));
      } else {
        LOGGER.error("Failed to add category: {}", category.getName());
        return ResponseEntity.badRequest().body(Map.of("message", "Failed to add category"));
      }
    }

    @Operation(summary = "Delete a category", description = "Removes a category from the database by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Category deleted successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to delete category"),
        @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Long id) {
      LOGGER.info("Attempting to delete category with ID: {}", id);
      if (categoryService.deleteCategory(id)) {
        return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
      } else {
        LOGGER.error("Failed to delete category with ID: {}", id);
        return ResponseEntity.badRequest().body(Map.of("message", "Failed to delete category"));
      }
    }
  }
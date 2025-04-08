package no.ntnu.aganBackend.controller.user.admin;

  import io.swagger.v3.oas.annotations.Operation;
  import io.swagger.v3.oas.annotations.responses.ApiResponse;
  import io.swagger.v3.oas.annotations.responses.ApiResponses;

  import java.util.Map;
  import no.ntnu.aganBackend.model.entity.content.Category;
  import no.ntnu.aganBackend.model.enums.Role;
  import no.ntnu.aganBackend.model.entity.user.User;
  import no.ntnu.aganBackend.service.user.AdminService;
  import org.slf4j.Logger;
  import org.slf4j.LoggerFactory;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.web.bind.annotation.PostMapping;
  import org.springframework.web.bind.annotation.RequestBody;
  import org.springframework.web.bind.annotation.RequestMapping;
  import org.springframework.web.bind.annotation.RestController;

  /**
   * The AdminController class provides REST endpoints for admin management operations.
   */
  @RestController
  public class AdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminService adminService;

    /**
     * Creates a new category.
     *
     * @param payload a map containing the userId, name, and description of the category
     * @return the created Category object
     */
    @Operation(summary = "Create a new category", description = "Creates a new category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Category created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping
    public Category createCategory(@RequestBody Map<String, String> payload) {
      return adminService.createCategory(Long.valueOf(payload.get("userId")), payload.get("name"),
          payload.get("description"));
    }

    /**
     * Deletes a category.
     *
     * @param payload a map containing the userId and categoryId
     * @return true if the category was deleted successfully, false otherwise
     */
    @Operation(summary = "Delete a category", description = "Deletes a category")
    @RequestMapping("/deleteCategory")
    public Boolean deleteCategory(@RequestBody Map<String, Long> payload) {
      return adminService.deleteCategory(payload.get("userId"), payload.get("categoryId"));
    }

    /**
     * Edits a category.
     *
     * @param payload a map containing the userId, categoryId, name, and description
     * @return the edited Category object
     */
    @Operation(summary = "Edit a category", description = "Edits a category")
    @RequestMapping("/editCategory")
    public Category editCategory(@RequestBody Map<String, String> payload) {
      return adminService.editCategory(Long.valueOf(payload.get("userId")),
          Long.valueOf(payload.get("categoryId")), payload.get("name"), payload.get("description"));
    }

    /**
     * Deletes an item.
     *
     * @param payload a map containing the userId and itemId
     * @return true if the item was deleted successfully, false otherwise
     */
    @Operation(summary = "Delete an item", description = "Deletes an item")
    @RequestMapping("/deleteItem")
    public Boolean deleteItem(@RequestBody Map<String, String> payload) {
      return adminService.deleteItem(Long.valueOf(payload.get("userId")),
          Long.valueOf(payload.get("itemId")));
    }

    /**
     * Deletes a user.
     *
     * @param payload a map containing the userId and userToDelete
     * @return true if the user was deleted successfully, false otherwise
     */
    @Operation(summary = "Deletes a user", description = "Deletes a user")
    @RequestMapping("/deleteUser")
    public Boolean deleteUser(@RequestBody Map<String, Long> payload) {
      return adminService.deleteUser(payload.get("userId"), payload.get("userToDelete"));
    }

    /**
     * Edits a user's role.
     *
     * @param payload a map containing the userId, userToEdit, and role
     * @return the edited User object
     */
    @Operation(summary = "Edit a user's role", description = "Edits a user's role")
    @RequestMapping("/editUserRole")
    public User editUserRole(@RequestBody Map<String, String> payload) {
      Long userId = Long.parseLong(payload.get("userId"));
      Long userToEdit = Long.parseLong(payload.get("userToEdit"));
      Role role = Role.valueOf(payload.get("role"));

      return adminService.editRole(userId, userToEdit, role);
    }

  }
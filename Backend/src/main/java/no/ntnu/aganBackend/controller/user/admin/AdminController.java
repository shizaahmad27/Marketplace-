package no.ntnu.aganBackend.controller.user.admin;

 import io.swagger.v3.oas.annotations.Operation;
 import io.swagger.v3.oas.annotations.responses.ApiResponse;
 import io.swagger.v3.oas.annotations.responses.ApiResponses;
 import io.swagger.v3.oas.annotations.tags.Tag;
 import java.util.Map;
 import no.ntnu.aganBackend.model.entity.content.Category;
 import no.ntnu.aganBackend.model.enums.Role;
 import no.ntnu.aganBackend.model.entity.user.User;
 import no.ntnu.aganBackend.service.user.AdminService;
 import org.slf4j.Logger;
 import org.slf4j.LoggerFactory;
 import org.springframework.beans.factory.annotation.Autowired;
 import org.springframework.web.bind.annotation.DeleteMapping;
 import org.springframework.web.bind.annotation.PostMapping;
 import org.springframework.web.bind.annotation.PutMapping;
 import org.springframework.web.bind.annotation.RequestBody;
 import org.springframework.web.bind.annotation.RequestMapping;
 import org.springframework.web.bind.annotation.RestController;

 @Tag(name = "Admin", description = "Endpoints for admin management operations")
 @RestController
 @RequestMapping("/api/admin")
 public class AdminController {
   private static final Logger LOGGER = LoggerFactory.getLogger(AdminController.class);

   @Autowired
   private AdminService adminService;

   @Operation(summary = "Create a new category", description = "Creates a new category")
   @ApiResponses(value = {
       @ApiResponse(responseCode = "201", description = "Category created successfully"),
       @ApiResponse(responseCode = "400", description = "Invalid input"),
       @ApiResponse(responseCode = "401", description = "Unauthorized")
   })
   @PostMapping("/category")
   public Category createCategory(@RequestBody Map<String, String> payload) {
     LOGGER.info("Creating category with name: {}", payload.get("name"));
     return adminService.createCategory(Long.valueOf(payload.get("userId")), payload.get("name"),
         payload.get("description"));
   }

   @Operation(summary = "Delete a category", description = "Deletes a category")
   @ApiResponses(value = {
       @ApiResponse(responseCode = "200", description = "Category deleted successfully"),
       @ApiResponse(responseCode = "400", description = "Invalid input"),
       @ApiResponse(responseCode = "401", description = "Unauthorized"),
       @ApiResponse(responseCode = "404", description = "Category not found")
   })
   @DeleteMapping("/category")
   public Boolean deleteCategory(@RequestBody Map<String, Long> payload) {
     LOGGER.info("Deleting category with ID: {}", payload.get("categoryId"));
     return adminService.deleteCategory(payload.get("userId"), payload.get("categoryId"));
   }

   @Operation(summary = "Edit a category", description = "Edits a category")
   @ApiResponses(value = {
       @ApiResponse(responseCode = "200", description = "Category updated successfully"),
       @ApiResponse(responseCode = "400", description = "Invalid input"),
       @ApiResponse(responseCode = "401", description = "Unauthorized"),
       @ApiResponse(responseCode = "404", description = "Category not found")
   })
   @PutMapping("/category")
   public Category editCategory(@RequestBody Map<String, String> payload) {
     LOGGER.info("Editing category with ID: {}", payload.get("categoryId"));
     return adminService.editCategory(Long.valueOf(payload.get("userId")),
         Long.valueOf(payload.get("categoryId")), payload.get("name"), payload.get("description"));
   }

   @Operation(summary = "Delete an item", description = "Deletes an item")
   @ApiResponses(value = {
       @ApiResponse(responseCode = "200", description = "Item deleted successfully"),
       @ApiResponse(responseCode = "400", description = "Invalid input"),
       @ApiResponse(responseCode = "401", description = "Unauthorized"),
       @ApiResponse(responseCode = "404", description = "Item not found")
   })
   @DeleteMapping("/item")
   public Boolean deleteItem(@RequestBody Map<String, String> payload) {
     LOGGER.info("Deleting item with ID: {}", payload.get("itemId"));
     return adminService.deleteItem(Long.valueOf(payload.get("userId")),
         Long.valueOf(payload.get("itemId")));
   }

   @Operation(summary = "Delete a user", description = "Deletes a user")
   @ApiResponses(value = {
       @ApiResponse(responseCode = "200", description = "User deleted successfully"),
       @ApiResponse(responseCode = "400", description = "Invalid input"),
       @ApiResponse(responseCode = "401", description = "Unauthorized"),
       @ApiResponse(responseCode = "404", description = "User not found")
   })
   @DeleteMapping("/user")
   public Boolean deleteUser(@RequestBody Map<String, Long> payload) {
     LOGGER.info("Deleting user with ID: {}", payload.get("userToDelete"));
     return adminService.deleteUser(payload.get("userId"), payload.get("userToDelete"));
   }

   @Operation(summary = "Edit a user's role", description = "Edits a user's role")
   @ApiResponses(value = {
       @ApiResponse(responseCode = "200", description = "User role updated successfully"),
       @ApiResponse(responseCode = "400", description = "Invalid input"),
       @ApiResponse(responseCode = "401", description = "Unauthorized"),
       @ApiResponse(responseCode = "404", description = "User not found")
   })
   @PutMapping("/user/role")
   public User editUserRole(@RequestBody Map<String, String> payload) {
     Long userId = Long.parseLong(payload.get("userId"));
     Long userToEdit = Long.parseLong(payload.get("userToEdit"));
     Role role = Role.valueOf(payload.get("role"));

     LOGGER.info("Updating role for user ID: {} to {}", userToEdit, role);
     return adminService.editRole(userId, userToEdit, role);
   }
 }
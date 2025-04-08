package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminCategoryRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminItemRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminUserRepository;
import no.ntnu.aganBackend.service.item.operations.BookmarkedItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
  private final AdminUserRepository adminUserRepository;
  private final AdminItemRepository adminItemRepository;
  private final AdminCategoryRepository adminCategoryRepository;
  private final UserRepository userRepository;
  private final CategoryRepository categoryRepository;
  private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkedItemService.class);


  public AdminService(AdminUserRepository adminUserRepository,
                      AdminItemRepository adminItemRepository,
                      AdminCategoryRepository adminCategoryRepository,
                      UserRepository userRepository, CategoryRepository categoryRepository) {
    this.adminUserRepository = adminUserRepository;
    this.adminItemRepository = adminItemRepository;
    this.adminCategoryRepository = adminCategoryRepository;
    this.userRepository = userRepository;
    this.categoryRepository = categoryRepository;
  }

  /**
   * Creates a new category.
   * @param userId the ID of the user creating the category.
   * @param name the name of the category.
   * @param description the description of the category.
   * @return the created category.
   */
  public Category createCategory(Long userId, String name, String description) {
    LOGGER.info("Adding category with name {} and description {}", name, description);

    // Check if user is admin
    if (!verifyUserIsAdmin(userId)) {
      LOGGER.error("User is not admin");
      return null;
    }

    // Add category
    Category category = new Category();

    category.setName(name);
    category.setDescription(description);
    category.setId(adminCategoryRepository.saveCategory(category));

    return category;
  }

  /**
   * Deletes a category.
   *
   * @param userId the ID of the user deleting the category.
   * @param categoryId the ID of the category to delete.
   * @return true if the category was deleted, false otherwise.
   */

  public Boolean deleteCategory(Long userId, Long categoryId) {
    LOGGER.info("Deleting category with id {}", categoryId);

    // Check if user is admin
    if (!verifyUserIsAdmin(userId)) {
      LOGGER.error("User is not admin");
      return false;
    }

    // Delete category
    adminCategoryRepository.deleteCategoryById(categoryId);
    return true;
  }

  /**
   * Edits a category.
   *
   * @param userId the ID of the user editing the category.
   * @param categoryId the ID of the category to edit.
   * @param name the new name of the category.
   * @param description the new description of the category.
   * @return the edited category.
   */
  public Category editCategory(Long userId, Long categoryId, String name, String description) {
    LOGGER.info("Editing category with id {}", categoryId);

    // Check if user is admin
    if (!verifyUserIsAdmin(userId)) {
      LOGGER.error("User is not admin");
      return null;
    }

    // Edit category
    adminCategoryRepository.editNameById(categoryId, name);
    adminCategoryRepository.editDescriptionById(categoryId, description);

    return categoryRepository.findCategoryById(categoryId);
  }

  /**
   * Deletes an item.
   *
   * @param userId the ID of the user deleting the item.
   * @param itemId the ID of the item to delete.
   * @return true if the item was deleted, false otherwise.
   */

  public Boolean deleteItem(Long userId, Long itemId) {
    LOGGER.info("Deleting item with id {}", itemId);
    // Check if user is admin
    if (!verifyUserIsAdmin(userId)) {
      LOGGER.error("User is not admin");
      return false;
    }

    // Delete item
    adminItemRepository.deleteItemById(itemId);
    return true;
  }

  /**
   * Deletes a user.
   *
   * @param userId the ID of the user deleting the user.
   * @param userIdToDelete the ID of the user to delete.
   * @return true if the user was deleted, false otherwise.
   */

  public Boolean deleteUser(Long userId, Long userIdToDelete) {
    LOGGER.info("Deleting user with id {}", userIdToDelete);
    // Check if user is admin
    if (!verifyUserIsAdmin(userId)) {
      LOGGER.info("User is not admin");
      return false;
    }

    // Delete user
    adminUserRepository.deleteUserById(userIdToDelete);
    return true;
  }

  /**
   * Edits a user's role.
   *
   * @param userId the ID of the user editing the role.
   * @param userIdToEdit the ID of the user to edit.
   * @param newRole the new role of the user.
   * @return the edited user.
   */

  public User editRole(Long userId, Long userIdToEdit, Role newRole) {
    LOGGER.info("Editing role for user with id {}", userIdToEdit);

    // Check if user is admin
    if (!verifyUserIsAdmin(userId)) {
      LOGGER.info("User is not admin");
      return null;
    }

    // Edit role
    adminUserRepository.editRoleById(userIdToEdit, newRole);
    return userRepository.findUserById(userIdToEdit);
  }

  /**
   * Verifies that a user is an admin.
   *
   * @param userId the ID of the user to verify.
   * @return true if the user is an admin, false otherwise.
   */


  private Boolean verifyUserIsAdmin(Long userId) {
    return userRepository.findUserById(userId).getRole() == Role.ADMIN;
  }


}

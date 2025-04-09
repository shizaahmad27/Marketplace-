package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminCategoryRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminItemRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

  /**
   * <h3>Admin Service</h3>
   *
   * <p>This service handles operations that require administrator privileges.
   * Responsibility: Provides administrative functionality for managing categories, items, and users.</p>
   *
   * @see no.ntnu.aganBackend.persistence.repository.admin.AdminUserRepository
   * @see no.ntnu.aganBackend.persistence.repository.admin.AdminItemRepository
   * @see no.ntnu.aganBackend.persistence.repository.admin.AdminCategoryRepository
   * @see no.ntnu.aganBackend.model.entity.content.Category
   * @see no.ntnu.aganBackend.model.entity.user.User
   * @see no.ntnu.aganBackend.model.enums.Role
   */
@Service
public class AdminService {
  /**
   * Repository for administrative user operations.
   */
  private final AdminUserRepository adminUserRepository;

  /**
   * Repository for administrative item operations.
   */
  private final AdminItemRepository adminItemRepository;

  /**
   * Repository for administrative category operations.
   */
  private final AdminCategoryRepository adminCategoryRepository;

  /**
   * Repository for general user operations.
   */
  private final UserRepository userRepository;

  /**
   * Repository for general category operations.
   */
  private final CategoryRepository categoryRepository;

  /**
   * Logger for recording service operations and errors.
   */
  private static final Logger LOGGER = LoggerFactory.getLogger(AdminService.class);

  /**
   * Constructs an AdminService with the required repositories.
   *
   * @param adminUserRepository repository for administrative user operations
   * @param adminItemRepository repository for administrative item operations
   * @param adminCategoryRepository repository for administrative category operations
   * @param userRepository repository for general user operations
   * @param categoryRepository repository for general category operations
   */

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
   * @return the created category or null if creation failed.
   */
  public Category createCategory(Long userId, String name, String description) {
      if (verifyAdmin(userId)) return null;

      try {
          Category category = new Category();
          category.setName(name);
          category.setDescription(description);

          Long categoryId = adminCategoryRepository.saveCategory(category);
          if (categoryId != null) {
              category.setId(categoryId);
              return category;
          } else {
              LOGGER.error("Failed to save category with name {}", name);
              return null;
          }
      } catch (IllegalArgumentException e) {
          LOGGER.error("Invalid parameter when creating category: {}", e.getMessage());
          return null;
      } catch (DataIntegrityViolationException e) {
          LOGGER.error("Constraint violation when creating category {}: {}", name, e.getMessage());
          return null;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when creating category {}: {}", name, e.getMessage());
          return null;
      }
  }


  /**
   * Deletes a category.
   *
   * @param userId the ID of the user deleting the category.
   * @param categoryId the ID of the category to delete.
   * @return true if the category was deleted, false otherwise.
   */
  public Boolean deleteCategory(Long userId, Long categoryId) {
    if (verifyAdmin(userId)) return null;

    try {
        return adminCategoryRepository.deleteCategoryById(categoryId);
    } catch (IllegalArgumentException e) {
        LOGGER.error("Invalid parameter: {}", e.getMessage());
        return false;
    } catch (DataIntegrityViolationException e) {
        LOGGER.error("Cannot delete category with ID {} because it has dependent records", categoryId);
        return false;
    } catch (DataAccessException e) {
        LOGGER.error("Database error when deleting category with ID {}: {}", categoryId, e.getMessage());
        return false;
    }
  }

  /**
   * Edits a category.
   *
   * @param userId the ID of the user editing the category.
   * @param categoryId the ID of the category to edit.
   * @param name the new name of the category.
   * @param description the new description of the category.
   * @return the edited category or null if editing failed.
   */
  public Category editCategory(Long userId, Long categoryId, String name, String description) {
      if (verifyAdmin(userId)) return null;

      try {
          boolean nameUpdated = adminCategoryRepository.editNameById(categoryId, name);
          boolean descriptionUpdated = adminCategoryRepository.editDescriptionById(categoryId, description);

          if (nameUpdated || descriptionUpdated) {
              return categoryRepository.findCategoryById(categoryId);
          } else {
              LOGGER.error("Category with ID {} not found", categoryId);
              return null;
          }
      } catch (IllegalArgumentException e) {
          LOGGER.error("Invalid parameter when editing category {}: {}", categoryId, e.getMessage());
          return null;
      } catch (DataIntegrityViolationException e) {
          LOGGER.error("Constraint violation when editing category {}: {}", categoryId, e.getMessage());
          return null;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when editing category {}: {}", categoryId, e.getMessage());
          return null;
      }
  }

  /**
   * Deletes an item.
   *
   * @param userId the ID of the user deleting the item.
   * @param itemId the ID of the item to delete.
   * @return true if the item was deleted, false otherwise.
   */
  public Boolean deleteItem(Long userId, Long itemId) {
      if (verifyAdmin(userId)) return null;

      try {
          return adminItemRepository.deleteItemById(itemId);
      } catch (IllegalArgumentException e) {
          LOGGER.error("Invalid parameter: {}", e.getMessage());
          return false;
      } catch (DataIntegrityViolationException e) {
          LOGGER.error("Cannot delete item with ID {} because it has dependent records", itemId);
          return false;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when deleting item with ID {}: {}", itemId, e.getMessage());
          return false;
      }
  }

  /**
   * Deletes a user.
   *
   * @param userId the ID of the user deleting the user.
   * @param userIdToDelete the ID of the user to delete.
   * @return true if the user was deleted, false otherwise.
   */
  public Boolean deleteUser(Long userId, Long userIdToDelete) {
      if (verifyAdmin(userId)) return null;

      try {
          return adminUserRepository.deleteUserById(userIdToDelete);
      } catch (IllegalArgumentException e) {
          LOGGER.error("Invalid parameter: {}", e.getMessage());
          return false;
      } catch (DataIntegrityViolationException e) {
          LOGGER.error("Cannot delete user with ID {} because it has dependent records", userIdToDelete);
          return false;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when deleting user with ID {}: {}", userIdToDelete, e.getMessage());
          return false;
      }
  }

  /**
   * Edits a user's role.
   *
   * @param userId the ID of the user editing the role.
   * @param userIdToEdit the ID of the user to edit.
   * @param newRole the new role of the user.
   * @return the edited user, or null if editing failed or user lacks permission.
   */
  public User editRole(Long userId, Long userIdToEdit, Role newRole) {
      if (verifyAdmin(userId)) return null;

      try {
          boolean success = adminUserRepository.editRoleById(userIdToEdit, newRole);
          if (success) {
              return userRepository.findUserById(userIdToEdit);
          } else {
              LOGGER.error("Failed to update role for user with ID {}", userIdToEdit);
              return null;
          }
      } catch (IllegalArgumentException e) {
          LOGGER.error("Invalid parameter when updating role: {}", e.getMessage());
          return null;
      } catch (DataIntegrityViolationException e) {
          LOGGER.error("Constraint violation when updating role for user with ID {}: {}", userIdToEdit, e.getMessage());
          return null;
      } catch (DataAccessException e) {
          LOGGER.error("Database error when updating role for user with ID {}: {}", userIdToEdit, e.getMessage());
          return null;
      }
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

  /**
   * Verifies that a user is an admin and logs an error if not.
   * @param userId the ID of the user to verify.
   * @return true if the user is not an admin, false otherwise.
   */

  private boolean verifyAdmin(Long userId) {
    if (!verifyUserIsAdmin(userId)) {
      LOGGER.error("User is not admin");
      return true;
    }
    return false;
  }


}

package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.persistence.repository.admin.AdminCategoryRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminItemRepository;
import no.ntnu.aganBackend.persistence.repository.admin.AdminUserRepository;
import no.ntnu.aganBackend.persistence.repository.content.CategoryRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Admin Service Tests")
class AdminServiceTest {

  @Mock
  private AdminUserRepository adminUserRepository;

  @Mock
  private AdminItemRepository adminItemRepository;

  @Mock
  private AdminCategoryRepository adminCategoryRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private CategoryRepository categoryRepository;

  @InjectMocks
  private AdminService adminService;

  private User adminUser;
  private User regularUser;
  private Category testCategory;

  private final Long adminUserId = 1L;
  private final Long regularUserId = 2L;
  private final Long categoryId = 3L;
  private final Long itemId = 4L;
  private final String categoryName = "Test Category";
  private final String categoryDescription = "Test Description";

  @BeforeEach
  void setUp() {
    adminUser = new User();
    adminUser.setId(adminUserId);
    adminUser.setRole(Role.ADMIN);

    regularUser = new User();
    regularUser.setId(regularUserId);
    regularUser.setRole(Role.USER);

    testCategory = new Category();
    testCategory.setId(categoryId);
    testCategory.setName(categoryName);
    testCategory.setDescription(categoryDescription);
  }

  @Nested
  @DisplayName("Create Category Tests")
  class CreateCategoryTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Admin user creates category successfully")
      void testCreateCategory_AdminUser_Success() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.saveCategory(any(Category.class))).thenReturn(categoryId);

        Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

        assertNotNull(result);
        assertEquals(categoryId, result.getId());
        assertEquals(categoryName, result.getName());
        assertEquals(categoryDescription, result.getDescription());

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).saveCategory(any(Category.class));
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Non-admin user cannot create category")
      void testCreateCategory_NonAdminUser() {
        when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

        Category result = adminService.createCategory(regularUserId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(regularUserId);
        verify(adminCategoryRepository, never()).saveCategory(any(Category.class));
      }

      @Test
      @DisplayName("Category save fails")
      void testCreateCategory_SaveFailed() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.saveCategory(any(Category.class))).thenReturn(null);

        Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).saveCategory(any(Category.class));
      }

      @Test
      @DisplayName("Illegal argument exception during category creation")
      void testCreateCategory_IllegalArgumentException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.saveCategory(any(Category.class)))
            .thenThrow(new IllegalArgumentException("Invalid parameter"));

        Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).saveCategory(any(Category.class));
      }

      @Test
      @DisplayName("Data integrity violation during category creation")
      void testCreateCategory_DataIntegrityViolationException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.saveCategory(any(Category.class)))
            .thenThrow(new DataIntegrityViolationException("Constraint violation"));

        Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).saveCategory(any(Category.class));
      }

      @Test
      @DisplayName("Data access exception during category creation")
      void testCreateCategory_DataAccessException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.saveCategory(any(Category.class)))
            .thenThrow(new DataAccessException("Database error") {});

        Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).saveCategory(any(Category.class));
      }
    }
  }

  @Nested
  @DisplayName("Delete Category Tests")
  class DeleteCategoryTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Admin user deletes category successfully")
      void testDeleteCategory_AdminUser_Success() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.deleteCategoryById(categoryId)).thenReturn(true);

        Boolean result = adminService.deleteCategory(adminUserId, categoryId);

        assertTrue(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).deleteCategoryById(categoryId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Non-admin user cannot delete category")
      void testDeleteCategory_NonAdminUser() {
        when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

        Boolean result = adminService.deleteCategory(regularUserId, categoryId);

        assertNull(result);

        verify(userRepository).findUserById(regularUserId);
        verify(adminCategoryRepository, never()).deleteCategoryById(anyLong());
      }

      @Test
      @DisplayName("Category deletion fails")
      void testDeleteCategory_DeleteFailed() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.deleteCategoryById(categoryId)).thenReturn(false);

        Boolean result = adminService.deleteCategory(adminUserId, categoryId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).deleteCategoryById(categoryId);
      }

      @Test
      @DisplayName("Illegal argument exception during category deletion")
      void testDeleteCategory_IllegalArgumentException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.deleteCategoryById(categoryId))
            .thenThrow(new IllegalArgumentException("Invalid parameter"));

        Boolean result = adminService.deleteCategory(adminUserId, categoryId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).deleteCategoryById(categoryId);
      }

      @Test
      @DisplayName("Data integrity violation during category deletion")
      void testDeleteCategory_DataIntegrityViolationException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.deleteCategoryById(categoryId))
            .thenThrow(new DataIntegrityViolationException("Constraint violation"));

        Boolean result = adminService.deleteCategory(adminUserId, categoryId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).deleteCategoryById(categoryId);
      }

      @Test
      @DisplayName("Data access exception during category deletion")
      void testDeleteCategory_DataAccessException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.deleteCategoryById(categoryId))
            .thenThrow(new DataAccessException("Database error") {});

        Boolean result = adminService.deleteCategory(adminUserId, categoryId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).deleteCategoryById(categoryId);
      }
    }
  }

  @Nested
  @DisplayName("Edit Category Tests")
  class EditCategoryTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Admin user edits category successfully")
      void testEditCategory_AdminUser_Success() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.editNameById(categoryId, categoryName)).thenReturn(true);
        when(adminCategoryRepository.editDescriptionById(categoryId, categoryDescription)).thenReturn(true);
        when(categoryRepository.findCategoryById(categoryId)).thenReturn(testCategory);

        Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

        assertNotNull(result);
        assertEquals(testCategory, result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).editNameById(categoryId, categoryName);
        verify(adminCategoryRepository).editDescriptionById(categoryId, categoryDescription);
        verify(categoryRepository).findCategoryById(categoryId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Non-admin user cannot edit category")
      void testEditCategory_NonAdminUser() {
        when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

        Category result = adminService.editCategory(regularUserId, categoryId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(regularUserId);
        verify(adminCategoryRepository, never()).editNameById(anyLong(), anyString());
        verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
      }

      @Test
      @DisplayName("Category update fails")
      void testEditCategory_UpdateFailed() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.editNameById(categoryId, categoryName)).thenReturn(false);
        when(adminCategoryRepository.editDescriptionById(categoryId, categoryDescription)).thenReturn(false);

        Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).editNameById(categoryId, categoryName);
        verify(adminCategoryRepository).editDescriptionById(categoryId, categoryDescription);
        verify(categoryRepository, never()).findCategoryById(anyLong());
      }

      @Test
      @DisplayName("Illegal argument exception during category edit")
      void testEditCategory_IllegalArgumentException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.editNameById(categoryId, categoryName))
            .thenThrow(new IllegalArgumentException("Invalid parameter"));

        Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).editNameById(categoryId, categoryName);
        verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
      }

      @Test
      @DisplayName("Data integrity violation during category edit")
      void testEditCategory_DataIntegrityViolationException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.editNameById(categoryId, categoryName))
            .thenThrow(new DataIntegrityViolationException("Constraint violation"));

        Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).editNameById(categoryId, categoryName);
        verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
      }

      @Test
      @DisplayName("Data access exception during category edit")
      void testEditCategory_DataAccessException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminCategoryRepository.editNameById(categoryId, categoryName))
            .thenThrow(new DataAccessException("Database error") {});

        Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminCategoryRepository).editNameById(categoryId, categoryName);
        verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
      }
    }
  }

  @Nested
  @DisplayName("Delete Item Tests")
  class DeleteItemTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Admin user deletes item successfully")
      void testDeleteItem_AdminUser_Success() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminItemRepository.deleteItemById(itemId)).thenReturn(true);

        Boolean result = adminService.deleteItem(adminUserId, itemId);

        assertTrue(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminItemRepository).deleteItemById(itemId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Non-admin user cannot delete item")
      void testDeleteItem_NonAdminUser() {
        when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

        Boolean result = adminService.deleteItem(regularUserId, itemId);

        assertNull(result);

        verify(userRepository).findUserById(regularUserId);
        verify(adminItemRepository, never()).deleteItemById(anyLong());
      }

      @Test
      @DisplayName("Item deletion fails")
      void testDeleteItem_DeleteFailed() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminItemRepository.deleteItemById(itemId)).thenReturn(false);

        Boolean result = adminService.deleteItem(adminUserId, itemId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminItemRepository).deleteItemById(itemId);
      }

      @Test
      @DisplayName("Illegal argument exception during item deletion")
      void testDeleteItem_IllegalArgumentException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminItemRepository.deleteItemById(itemId))
            .thenThrow(new IllegalArgumentException("Invalid parameter"));

        Boolean result = adminService.deleteItem(adminUserId, itemId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminItemRepository).deleteItemById(itemId);
      }

      @Test
      @DisplayName("Data integrity violation during item deletion")
      void testDeleteItem_DataIntegrityViolationException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminItemRepository.deleteItemById(itemId))
            .thenThrow(new DataIntegrityViolationException("Constraint violation"));

        Boolean result = adminService.deleteItem(adminUserId, itemId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminItemRepository).deleteItemById(itemId);
      }

      @Test
      @DisplayName("Data access exception during item deletion")
      void testDeleteItem_DataAccessException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminItemRepository.deleteItemById(itemId))
            .thenThrow(new DataAccessException("Database error") {});

        Boolean result = adminService.deleteItem(adminUserId, itemId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminItemRepository).deleteItemById(itemId);
      }
    }
  }

  @Nested
  @DisplayName("Delete User Tests")
  class DeleteUserTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Admin user deletes another user successfully")
      void testDeleteUser_AdminUser_Success() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.deleteUserById(regularUserId)).thenReturn(true);

        Boolean result = adminService.deleteUser(adminUserId, regularUserId);

        assertTrue(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).deleteUserById(regularUserId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Non-admin user cannot delete another user")
      void testDeleteUser_NonAdminUser() {
        when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

        Boolean result = adminService.deleteUser(regularUserId, adminUserId);

        assertNull(result);

        verify(userRepository).findUserById(regularUserId);
        verify(adminUserRepository, never()).deleteUserById(anyLong());
      }

      @Test
      @DisplayName("User deletion fails")
      void testDeleteUser_DeleteFailed() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.deleteUserById(regularUserId)).thenReturn(false);

        Boolean result = adminService.deleteUser(adminUserId, regularUserId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).deleteUserById(regularUserId);
      }

      @Test
      @DisplayName("Illegal argument exception during user deletion")
      void testDeleteUser_IllegalArgumentException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.deleteUserById(regularUserId))
            .thenThrow(new IllegalArgumentException("Invalid parameter"));

        Boolean result = adminService.deleteUser(adminUserId, regularUserId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).deleteUserById(regularUserId);
      }

      @Test
      @DisplayName("Data integrity violation during user deletion")
      void testDeleteUser_DataIntegrityViolationException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.deleteUserById(regularUserId))
            .thenThrow(new DataIntegrityViolationException("Constraint violation"));

        Boolean result = adminService.deleteUser(adminUserId, regularUserId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).deleteUserById(regularUserId);
      }

      @Test
      @DisplayName("Data access exception during user deletion")
      void testDeleteUser_DataAccessException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.deleteUserById(regularUserId))
            .thenThrow(new DataAccessException("Database error") {});

        Boolean result = adminService.deleteUser(adminUserId, regularUserId);

        assertFalse(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).deleteUserById(regularUserId);
      }
    }
  }

  @Nested
  @DisplayName("Edit Role Tests")
  class EditRoleTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Admin user edits role successfully")
      void testEditRole_AdminUser_Success() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN)).thenReturn(true);
        when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

        User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

        assertNotNull(result);
        assertEquals(regularUser, result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
        verify(userRepository).findUserById(regularUserId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Non-admin user cannot edit roles")
      void testEditRole_NonAdminUser() {
        when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

        User result = adminService.editRole(regularUserId, adminUserId, Role.USER);

        assertNull(result);

        verify(userRepository).findUserById(regularUserId);
        verify(adminUserRepository, never()).editRoleById(anyLong(), any(Role.class));
      }

      @Test
      @DisplayName("Role update fails")
      void testEditRole_UpdateFailed() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN)).thenReturn(false);

        User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
        verify(userRepository, never()).findUserById(regularUserId);
      }

      @Test
      @DisplayName("Illegal argument exception during role edit")
      void testEditRole_IllegalArgumentException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN))
            .thenThrow(new IllegalArgumentException("Invalid parameter"));

        User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
        verify(userRepository, never()).findUserById(regularUserId);
      }

      @Test
      @DisplayName("Data integrity violation during role edit")
      void testEditRole_DataIntegrityViolationException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN))
            .thenThrow(new DataIntegrityViolationException("Constraint violation"));

        User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
        verify(userRepository, never()).findUserById(regularUserId);
      }

      @Test
      @DisplayName("Data access exception during role edit")
      void testEditRole_DataAccessException() {
        when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
        when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN))
            .thenThrow(new DataAccessException("Database error") {});

        User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

        assertNull(result);

        verify(userRepository).findUserById(adminUserId);
        verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
        verify(userRepository, never()).findUserById(regularUserId);
      }
    }
  }
}
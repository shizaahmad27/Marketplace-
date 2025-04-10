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
    // Set up admin user
    adminUser = new User();
    adminUser.setId(adminUserId);
    adminUser.setRole(Role.ADMIN);

    // Set up regular user
    regularUser = new User();
    regularUser.setId(regularUserId);
    regularUser.setRole(Role.USER);

    // Set up test category
    testCategory = new Category();
    testCategory.setId(categoryId);
    testCategory.setName(categoryName);
    testCategory.setDescription(categoryDescription);
  }

  @Test
  void testCreateCategory_AdminUser_Success() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.saveCategory(any(Category.class))).thenReturn(categoryId);

    // Act
    Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

    // Assert
    assertNotNull(result);
    assertEquals(categoryId, result.getId());
    assertEquals(categoryName, result.getName());
    assertEquals(categoryDescription, result.getDescription());

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).saveCategory(any(Category.class));
  }

  @Test
  void testCreateCategory_NonAdminUser() {
    // Arrange
    when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

    // Act
    Category result = adminService.createCategory(regularUserId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(regularUserId);
    verify(adminCategoryRepository, never()).saveCategory(any(Category.class));
  }

  @Test
  void testCreateCategory_SaveFailed() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.saveCategory(any(Category.class))).thenReturn(null);

    // Act
    Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).saveCategory(any(Category.class));
  }

  @Test
  void testCreateCategory_IllegalArgumentException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.saveCategory(any(Category.class)))
        .thenThrow(new IllegalArgumentException("Invalid parameter"));

    // Act
    Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).saveCategory(any(Category.class));
  }

  @Test
  void testCreateCategory_DataIntegrityViolationException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.saveCategory(any(Category.class)))
        .thenThrow(new DataIntegrityViolationException("Constraint violation"));

    // Act
    Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).saveCategory(any(Category.class));
  }

  @Test
  void testCreateCategory_DataAccessException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.saveCategory(any(Category.class)))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    Category result = adminService.createCategory(adminUserId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).saveCategory(any(Category.class));
  }

  @Test
  void testDeleteCategory_AdminUser_Success() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.deleteCategoryById(categoryId)).thenReturn(true);

    // Act
    Boolean result = adminService.deleteCategory(adminUserId, categoryId);

    // Assert
    assertTrue(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).deleteCategoryById(categoryId);
  }

  @Test
  void testDeleteCategory_NonAdminUser() {
    // Arrange
    when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

    // Act
    Boolean result = adminService.deleteCategory(regularUserId, categoryId);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(regularUserId);
    verify(adminCategoryRepository, never()).deleteCategoryById(anyLong());
  }

  @Test
  void testDeleteCategory_DeleteFailed() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.deleteCategoryById(categoryId)).thenReturn(false);

    // Act
    Boolean result = adminService.deleteCategory(adminUserId, categoryId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).deleteCategoryById(categoryId);
  }

  @Test
  void testDeleteCategory_IllegalArgumentException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.deleteCategoryById(categoryId))
        .thenThrow(new IllegalArgumentException("Invalid parameter"));

    // Act
    Boolean result = adminService.deleteCategory(adminUserId, categoryId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).deleteCategoryById(categoryId);
  }

  @Test
  void testDeleteCategory_DataIntegrityViolationException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.deleteCategoryById(categoryId))
        .thenThrow(new DataIntegrityViolationException("Constraint violation"));

    // Act
    Boolean result = adminService.deleteCategory(adminUserId, categoryId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).deleteCategoryById(categoryId);
  }

  @Test
  void testDeleteCategory_DataAccessException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.deleteCategoryById(categoryId))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    Boolean result = adminService.deleteCategory(adminUserId, categoryId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).deleteCategoryById(categoryId);
  }

  @Test
  void testEditCategory_AdminUser_Success() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.editNameById(categoryId, categoryName)).thenReturn(true);
    when(adminCategoryRepository.editDescriptionById(categoryId, categoryDescription)).thenReturn(true);
    when(categoryRepository.findCategoryById(categoryId)).thenReturn(testCategory);

    // Act
    Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

    // Assert
    assertNotNull(result);
    assertEquals(testCategory, result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).editNameById(categoryId, categoryName);
    verify(adminCategoryRepository).editDescriptionById(categoryId, categoryDescription);
    verify(categoryRepository).findCategoryById(categoryId);
  }

  @Test
  void testEditCategory_NonAdminUser() {
    // Arrange
    when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

    // Act
    Category result = adminService.editCategory(regularUserId, categoryId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(regularUserId);
    verify(adminCategoryRepository, never()).editNameById(anyLong(), anyString());
    verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
  }

  @Test
  void testEditCategory_UpdateFailed() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.editNameById(categoryId, categoryName)).thenReturn(false);
    when(adminCategoryRepository.editDescriptionById(categoryId, categoryDescription)).thenReturn(false);

    // Act
    Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).editNameById(categoryId, categoryName);
    verify(adminCategoryRepository).editDescriptionById(categoryId, categoryDescription);
    verify(categoryRepository, never()).findCategoryById(anyLong());
  }

  @Test
  void testEditCategory_IllegalArgumentException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.editNameById(categoryId, categoryName))
        .thenThrow(new IllegalArgumentException("Invalid parameter"));

    // Act
    Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).editNameById(categoryId, categoryName);
    verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
  }

  @Test
  void testEditCategory_DataIntegrityViolationException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.editNameById(categoryId, categoryName))
        .thenThrow(new DataIntegrityViolationException("Constraint violation"));

    // Act
    Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).editNameById(categoryId, categoryName);
    verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
  }

  @Test
  void testEditCategory_DataAccessException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminCategoryRepository.editNameById(categoryId, categoryName))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    Category result = adminService.editCategory(adminUserId, categoryId, categoryName, categoryDescription);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminCategoryRepository).editNameById(categoryId, categoryName);
    verify(adminCategoryRepository, never()).editDescriptionById(anyLong(), anyString());
  }

  @Test
  void testDeleteItem_AdminUser_Success() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminItemRepository.deleteItemById(itemId)).thenReturn(true);

    // Act
    Boolean result = adminService.deleteItem(adminUserId, itemId);

    // Assert
    assertTrue(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminItemRepository).deleteItemById(itemId);
  }

  @Test
  void testDeleteItem_NonAdminUser() {
    // Arrange
    when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

    // Act
    Boolean result = adminService.deleteItem(regularUserId, itemId);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(regularUserId);
    verify(adminItemRepository, never()).deleteItemById(anyLong());
  }

  @Test
  void testDeleteItem_DeleteFailed() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminItemRepository.deleteItemById(itemId)).thenReturn(false);

    // Act
    Boolean result = adminService.deleteItem(adminUserId, itemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminItemRepository).deleteItemById(itemId);
  }

  @Test
  void testDeleteItem_IllegalArgumentException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminItemRepository.deleteItemById(itemId))
        .thenThrow(new IllegalArgumentException("Invalid parameter"));

    // Act
    Boolean result = adminService.deleteItem(adminUserId, itemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminItemRepository).deleteItemById(itemId);
  }

  @Test
  void testDeleteItem_DataIntegrityViolationException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminItemRepository.deleteItemById(itemId))
        .thenThrow(new DataIntegrityViolationException("Constraint violation"));

    // Act
    Boolean result = adminService.deleteItem(adminUserId, itemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminItemRepository).deleteItemById(itemId);
  }

  @Test
  void testDeleteItem_DataAccessException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminItemRepository.deleteItemById(itemId))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    Boolean result = adminService.deleteItem(adminUserId, itemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminItemRepository).deleteItemById(itemId);
  }

  @Test
  void testDeleteUser_AdminUser_Success() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.deleteUserById(regularUserId)).thenReturn(true);

    // Act
    Boolean result = adminService.deleteUser(adminUserId, regularUserId);

    // Assert
    assertTrue(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).deleteUserById(regularUserId);
  }

  @Test
  void testDeleteUser_NonAdminUser() {
    // Arrange
    when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

    // Act
    Boolean result = adminService.deleteUser(regularUserId, adminUserId);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(regularUserId);
    verify(adminUserRepository, never()).deleteUserById(anyLong());
  }

  @Test
  void testDeleteUser_DeleteFailed() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.deleteUserById(regularUserId)).thenReturn(false);

    // Act
    Boolean result = adminService.deleteUser(adminUserId, regularUserId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).deleteUserById(regularUserId);
  }

  @Test
  void testDeleteUser_IllegalArgumentException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.deleteUserById(regularUserId))
        .thenThrow(new IllegalArgumentException("Invalid parameter"));

    // Act
    Boolean result = adminService.deleteUser(adminUserId, regularUserId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).deleteUserById(regularUserId);
  }

  @Test
  void testDeleteUser_DataIntegrityViolationException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.deleteUserById(regularUserId))
        .thenThrow(new DataIntegrityViolationException("Constraint violation"));

    // Act
    Boolean result = adminService.deleteUser(adminUserId, regularUserId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).deleteUserById(regularUserId);
  }

  @Test
  void testDeleteUser_DataAccessException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.deleteUserById(regularUserId))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    Boolean result = adminService.deleteUser(adminUserId, regularUserId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).deleteUserById(regularUserId);
  }

  @Test
  void testEditRole_AdminUser_Success() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN)).thenReturn(true);
    when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

    // Act
    User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

    // Assert
    assertNotNull(result);
    assertEquals(regularUser, result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
    verify(userRepository).findUserById(regularUserId);
  }

  @Test
  void testEditRole_NonAdminUser() {
    // Arrange
    when(userRepository.findUserById(regularUserId)).thenReturn(regularUser);

    // Act
    User result = adminService.editRole(regularUserId, adminUserId, Role.USER);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(regularUserId);
    verify(adminUserRepository, never()).editRoleById(anyLong(), any(Role.class));
  }

  @Test
  void testEditRole_UpdateFailed() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN)).thenReturn(false);

    // Act
    User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
    verify(userRepository, never()).findUserById(regularUserId);
  }

  @Test
  void testEditRole_IllegalArgumentException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN))
        .thenThrow(new IllegalArgumentException("Invalid parameter"));

    // Act
    User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
    verify(userRepository, never()).findUserById(regularUserId);
  }

  @Test
  void testEditRole_DataIntegrityViolationException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN))
        .thenThrow(new DataIntegrityViolationException("Constraint violation"));

    // Act
    User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
    verify(userRepository, never()).findUserById(regularUserId);
  }

  @Test
  void testEditRole_DataAccessException() {
    // Arrange
    when(userRepository.findUserById(adminUserId)).thenReturn(adminUser);
    when(adminUserRepository.editRoleById(regularUserId, Role.ADMIN))
        .thenThrow(new DataAccessException("Database error") {});

    // Act
    User result = adminService.editRole(adminUserId, regularUserId, Role.ADMIN);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(userRepository).findUserById(adminUserId);
    verify(adminUserRepository).editRoleById(regularUserId, Role.ADMIN);
    verify(userRepository, never()).findUserById(regularUserId);
  }
}
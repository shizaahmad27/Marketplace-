package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.util.ReflectionTestUtils;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAuthServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Spy
  @InjectMocks
  private UserAuthService userAuthService;

  @Captor
  private ArgumentCaptor<User> userCaptor;

  @Mock
  private CustomUserDetailsService userDetailsService;

  private User testUser;
  private final String validFirstName = "John";
  private final String validLastName = "Doe";
  private final String validUsername = "johndoe";
  private final String validPassword = "password123";
  private final String validEmail = "john.doe@example.com";
  private final String hashedPassword = "hashedPassword123";
  private final Long validUserId = 1L;

  @BeforeEach
  void setUp() {
    // Set up test user
    testUser = new User();
    testUser.setId(validUserId);
    testUser.setFirstname(validFirstName);
    testUser.setLastname(validLastName);
    testUser.setUsername(validUsername);
    testUser.setPassword(hashedPassword);
    testUser.setEmail(validEmail);
    testUser.setRole(Role.USER);

    // Set up the userDetailsService field which is created in the constructor
    ReflectionTestUtils.setField(userAuthService, "userDetailsService", userDetailsService);
  }

  @Test
  void testRegisterUser_Success() throws RepositoryException {
    // Arrange
    when(userRepository.existsByEmail(validEmail)).thenReturn(false);
    when(passwordEncoder.encode(validPassword)).thenReturn(hashedPassword);
    when(userRepository.registerUser(any(User.class))).thenReturn(validUserId);

    // Act
    userAuthService.registerUser(validFirstName, validLastName, validUsername, validPassword, validEmail);

    // Assert
    verify(userRepository).existsByEmail(validEmail);
    verify(passwordEncoder).encode(validPassword);
    verify(userRepository).registerUser(userCaptor.capture());

    User capturedUser = userCaptor.getValue();
    assertNull(capturedUser.getId());
    assertEquals(validFirstName, capturedUser.getFirstname());
    assertEquals(validLastName, capturedUser.getLastname());
    assertEquals(validUsername, capturedUser.getUsername());
    assertEquals(hashedPassword, capturedUser.getPassword());
    assertEquals(validEmail, capturedUser.getEmail());
    assertEquals(Role.USER, capturedUser.getRole());
  }

  @Test
  void testRegisterUser_EmailAlreadyExists() throws RepositoryException {
    // Arrange
    when(userRepository.existsByEmail(validEmail)).thenReturn(true);

    // Act
    userAuthService.registerUser(validFirstName, validLastName, validUsername, validPassword, validEmail);

    // Assert
    verify(userRepository).existsByEmail(validEmail);
    verify(userRepository, never()).registerUser(any(User.class));
  }

  @Test
  void testRegisterUser_RepositoryException() throws RepositoryException {
    // Arrange
    when(userRepository.existsByEmail(validEmail)).thenReturn(false);
    when(passwordEncoder.encode(validPassword)).thenReturn(hashedPassword);
    when(userRepository.registerUser(any(User.class))).thenThrow(new RepositoryException("Database error"));

    // Act
    userAuthService.registerUser(validFirstName, validLastName, validUsername, validPassword, validEmail);

    // Assert
    verify(userRepository).existsByEmail(validEmail);
    verify(passwordEncoder).encode(validPassword);
    verify(userRepository).registerUser(any(User.class));
    // No exception should be thrown as the service handles it internally
  }

  @Test
  void testLogin_Success() throws UserNotFoundException {
    // Arrange
    UserDetails userDetails = mock(UserDetails.class);
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(userDetails);
    when(userDetails.getPassword()).thenReturn(hashedPassword);
    when(passwordEncoder.matches(validPassword, hashedPassword)).thenReturn(true);
    when(userRepository.existsByEmail(validEmail)).thenReturn(true);
    when(userRepository.findUserByEmail(validEmail)).thenReturn(testUser);

    // Act
    User result = userAuthService.login(validEmail, validPassword);

    // Assert
    assertNotNull(result);
    assertEquals(testUser, result);
    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder).matches(validPassword, hashedPassword);
    verify(userRepository).existsByEmail(validEmail);
    verify(userRepository).findUserByEmail(validEmail);
  }

  @Test
  void testLogin_InvalidPassword() throws UserNotFoundException {
    // Arrange
    UserDetails userDetails = mock(UserDetails.class);
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(userDetails);
    when(userDetails.getPassword()).thenReturn(hashedPassword);
    when(passwordEncoder.matches(validPassword, hashedPassword)).thenReturn(false);

    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> userAuthService.login(validEmail, validPassword));
    assertEquals("Login failed", exception.getMessage());

    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder).matches(validPassword, hashedPassword);
    verify(userRepository, never()).findUserByEmail(anyString());
  }

  @Test
  void testLogin_UserNotFound() throws UserNotFoundException {
    // Arrange
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(null);

    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> userAuthService.login(validEmail, validPassword));
    assertEquals("Login failed", exception.getMessage());

    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder, never()).matches(anyString(), anyString());
    verify(userRepository, never()).findUserByEmail(anyString());
  }

  @Test
  void testLogin_UserDoesNotExist() throws UserNotFoundException {
    // Arrange
    UserDetails userDetails = mock(UserDetails.class);
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(userDetails);
    when(userDetails.getPassword()).thenReturn(hashedPassword);
    when(passwordEncoder.matches(validPassword, hashedPassword)).thenReturn(true);
    when(userRepository.existsByEmail(validEmail)).thenReturn(false);

    // Act & Assert
    Exception exception = assertThrows(IllegalArgumentException.class,
        () -> userAuthService.login(validEmail, validPassword));
    assertEquals("Login failed", exception.getMessage());

    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder).matches(validPassword, hashedPassword);
    verify(userRepository).existsByEmail(validEmail);
    verify(userRepository, never()).findUserByEmail(anyString());
  }

  @Test
  void testUpdateUser_Success() throws RepositoryException {
    // Arrange
    when(userRepository.updateUser(testUser)).thenReturn(true);

    // Act
    boolean result = userAuthService.updateUser(testUser);

    // Assert
    assertTrue(result);
    verify(userRepository).updateUser(testUser);
  }

  @Test
  void testUpdateUser_Failed() throws RepositoryException {
    // Arrange
    when(userRepository.updateUser(testUser)).thenReturn(false);

    // Act
    boolean result = userAuthService.updateUser(testUser);

    // Assert
    assertFalse(result);
    verify(userRepository).updateUser(testUser);
  }

  @Test
  void testUpdateUser_RepositoryException() throws RepositoryException {
    // Arrange
    when(userRepository.updateUser(testUser)).thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = userAuthService.updateUser(testUser);

    // Assert
    assertFalse(result);
    verify(userRepository).updateUser(testUser);
  }

  @Test
  void testDeleteUser_Success() throws RepositoryException {
    // Arrange
    when(userRepository.deleteUser(validUserId)).thenReturn(true);

    // Act
    boolean result = userAuthService.deleteUser(validUserId);

    // Assert
    assertTrue(result);
    verify(userRepository).deleteUser(validUserId);
  }

  @Test
  void testDeleteUser_Failed() throws RepositoryException {
    // Arrange
    when(userRepository.deleteUser(validUserId)).thenReturn(false);

    // Act
    boolean result = userAuthService.deleteUser(validUserId);

    // Assert
    assertFalse(result);
    verify(userRepository).deleteUser(validUserId);
  }

  @Test
  void testDeleteUser_RepositoryException() throws RepositoryException {
    // Arrange
    when(userRepository.deleteUser(validUserId)).thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = userAuthService.deleteUser(validUserId);

    // Assert
    assertFalse(result);
    verify(userRepository).deleteUser(validUserId);
  }
}
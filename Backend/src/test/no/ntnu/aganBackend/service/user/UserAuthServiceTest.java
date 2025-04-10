package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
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
  testUser = new User();
  testUser.setId(validUserId);
  testUser.setFirstname(validFirstName);
  testUser.setLastname(validLastName);
  testUser.setUsername(validUsername);
  testUser.setPassword(hashedPassword);
  testUser.setEmail(validEmail);
  testUser.setRole(Role.USER);
  ReflectionTestUtils.setField(userAuthService, "userDetailsService", userDetailsService);
}

@Nested
@DisplayName("RegisterUser Tests")
class RegisterUserTests {

  @Test
  @DisplayName("registerUser Success")
  void testRegisterUser_Success() throws RepositoryException {
    when(userRepository.existsByEmail(validEmail)).thenReturn(false);
    when(passwordEncoder.encode(validPassword)).thenReturn(hashedPassword);
    when(userRepository.registerUser(any(User.class))).thenReturn(validUserId);
    userAuthService.registerUser(validFirstName, validLastName, validUsername, validPassword, validEmail);
    verify(userRepository).existsByEmail(validEmail);
    verify(passwordEncoder).encode(validPassword);
    verify(userRepository).registerUser(userCaptor.capture());
    User capturedUser = userCaptor.getValue();
    assertEquals(validFirstName, capturedUser.getFirstname());
    assertEquals(validLastName, capturedUser.getLastname());
    assertEquals(validUsername, capturedUser.getUsername());
    assertEquals(hashedPassword, capturedUser.getPassword());
    assertEquals(validEmail, capturedUser.getEmail());
    assertEquals(Role.USER, capturedUser.getRole());
  }

  @Test
  @DisplayName("registerUser RepositoryException")
  void testRegisterUser_RepositoryException() throws RepositoryException {
    when(userRepository.existsByEmail(validEmail)).thenReturn(false);
    when(passwordEncoder.encode(validPassword)).thenReturn(hashedPassword);
    when(userRepository.registerUser(any(User.class))).thenThrow(new RepositoryException("Database error"));
    userAuthService.registerUser(validFirstName, validLastName, validUsername, validPassword, validEmail);
    verify(userRepository).existsByEmail(validEmail);
    verify(passwordEncoder).encode(validPassword);
    verify(userRepository).registerUser(any(User.class));
  }
}

@Nested
@DisplayName("Login Tests")
class LoginTests {

  @Test
  @DisplayName("login Success")
  void testLogin_Success() throws UserNotFoundException {
    UserDetails userDetails = mock(UserDetails.class);
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(userDetails);
    when(userDetails.getPassword()).thenReturn(hashedPassword);
    when(passwordEncoder.matches(validPassword, hashedPassword)).thenReturn(true);
    when(userRepository.existsByEmail(validEmail)).thenReturn(true);
    when(userRepository.findUserByEmail(validEmail)).thenReturn(testUser);
    User result = userAuthService.login(validEmail, validPassword);
    assertNotNull(result);
    assertEquals(testUser, result);
    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder).matches(validPassword, hashedPassword);
    verify(userRepository).existsByEmail(validEmail);
    verify(userRepository).findUserByEmail(validEmail);
  }

  @Test
  @DisplayName("login InvalidPassword")
  void testLogin_InvalidPassword() throws UserNotFoundException {
    UserDetails userDetails = mock(UserDetails.class);
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(userDetails);
    when(userDetails.getPassword()).thenReturn(hashedPassword);
    when(passwordEncoder.matches(validPassword, hashedPassword)).thenReturn(false);
    Exception exception = assertThrows(IllegalArgumentException.class,
            () -> userAuthService.login(validEmail, validPassword));
    assertEquals("Login failed", exception.getMessage());
    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder).matches(validPassword, hashedPassword);
    verify(userRepository, never()).findUserByEmail(anyString());
  }

  @Test
  @DisplayName("login UserNotFound")
  void testLogin_UserNotFound() throws UserNotFoundException {
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(null);
    Exception exception = assertThrows(IllegalArgumentException.class,
            () -> userAuthService.login(validEmail, validPassword));
    assertEquals("Login failed", exception.getMessage());
    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder, never()).matches(anyString(), anyString());
    verify(userRepository, never()).findUserByEmail(anyString());
  }

  @Test
  @DisplayName("login UserDoesNotExist")
  void testLogin_UserDoesNotExist() throws UserNotFoundException {
    UserDetails userDetails = mock(UserDetails.class);
    when(userDetailsService.loadUserByUsername(validEmail)).thenReturn(userDetails);
    when(userDetails.getPassword()).thenReturn(hashedPassword);
    when(passwordEncoder.matches(validPassword, hashedPassword)).thenReturn(true);
    when(userRepository.existsByEmail(validEmail)).thenReturn(false);
    Exception exception = assertThrows(IllegalArgumentException.class,
            () -> userAuthService.login(validEmail, validPassword));
    assertEquals("Login failed", exception.getMessage());
    verify(userDetailsService).loadUserByUsername(validEmail);
    verify(passwordEncoder).matches(validPassword, hashedPassword);
    verify(userRepository).existsByEmail(validEmail);
    verify(userRepository, never()).findUserByEmail(anyString());
  }
}

@Nested
@DisplayName("UpdateUser Tests")
class UpdateUserTests {

  @Test
  @DisplayName("updateUser Success")
  void testUpdateUser_Success() throws RepositoryException {
    when(userRepository.updateUser(testUser)).thenReturn(true);
    boolean result = userAuthService.updateUser(testUser);
    assertTrue(result);
    verify(userRepository).updateUser(testUser);
  }

  @Test
  @DisplayName("updateUser Failed")
  void testUpdateUser_Failed() throws RepositoryException {
    when(userRepository.updateUser(testUser)).thenReturn(false);
    boolean result = userAuthService.updateUser(testUser);
    assertFalse(result);
    verify(userRepository).updateUser(testUser);
  }

  @Test
  @DisplayName("updateUser RepositoryException")
  void testUpdateUser_RepositoryException() throws RepositoryException {
    when(userRepository.updateUser(testUser)).thenThrow(new RepositoryException("Database error"));
    boolean result = userAuthService.updateUser(testUser);
    assertFalse(result);
    verify(userRepository).updateUser(testUser);
  }
}

@Nested
@DisplayName("DeleteUser Tests")
class DeleteUserTests {

  @Test
  @DisplayName("deleteUser Success")
  void testDeleteUser_Success() throws RepositoryException {
    when(userRepository.deleteUser(validUserId)).thenReturn(true);
    boolean result = userAuthService.deleteUser(validUserId);
    assertTrue(result);
    verify(userRepository).deleteUser(validUserId);
  }

  @Test
  @DisplayName("deleteUser Failed")
  void testDeleteUser_Failed() throws RepositoryException {
    when(userRepository.deleteUser(validUserId)).thenReturn(false);
    boolean result = userAuthService.deleteUser(validUserId);
    assertFalse(result);
    verify(userRepository).deleteUser(validUserId);
  }

  @Test
  @DisplayName("deleteUser RepositoryException")
  void testDeleteUser_RepositoryException() throws RepositoryException {
    when(userRepository.deleteUser(validUserId)).thenThrow(new RepositoryException("Database error"));
    boolean result = userAuthService.deleteUser(validUserId);
    assertFalse(result);
    verify(userRepository).deleteUser(validUserId);
  }
}
}

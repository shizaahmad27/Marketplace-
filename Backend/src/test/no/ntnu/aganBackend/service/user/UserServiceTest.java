package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private UserService userService;

  private User testUser;
  private final Long validUserId = 1L;
  private final String firstName = "John";
  private final String lastName = "Doe";

  @BeforeEach
  void setUp() {
    // Set up test user
    testUser = new User();
    testUser.setId(validUserId);
    testUser.setFirstname(firstName);
    testUser.setLastname(lastName);
  }

  @Test
  void testGetUserById_Success() throws UserNotFoundException {
    // Arrange
    when(userRepository.findUserById(validUserId)).thenReturn(testUser);

    // Act
    Map<String, Object> result = userService.getUserById(validUserId);

    // Assert
    assertNotNull(result);
    assertEquals(validUserId, result.get("id"));
    assertEquals(firstName, result.get("firstname"));
    assertEquals(lastName, result.get("lastname"));

    // Verify repository call
    verify(userRepository).findUserById(validUserId);
  }

  @Test
  void testGetUserById_UserNotFound() throws UserNotFoundException {
    // Arrange
    when(userRepository.findUserById(validUserId)).thenReturn(null);

    // Act
    Map<String, Object> result = userService.getUserById(validUserId);

    // Assert
    assertNull(result);

    // Verify repository call
    verify(userRepository).findUserById(validUserId);
  }

  @Test
  void testGetUserById_UserNotFoundException() throws UserNotFoundException {
    // Arrange
    when(userRepository.findUserById(validUserId)).thenThrow(new UserNotFoundException("User not found"));

    // Act
    Map<String, Object> result = userService.getUserById(validUserId);

    // Assert
    assertNull(result);

    // Verify repository call
    verify(userRepository).findUserById(validUserId);
  }
}
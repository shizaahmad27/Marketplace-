package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
    testUser = new User();
    testUser.setId(validUserId);
    testUser.setFirstname(firstName);
    testUser.setLastname(lastName);
  }

  @Nested
  @DisplayName("Get User By ID Tests")
  class GetUserByIdTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Get user successfully")
      void testGetUserById_Success() throws UserNotFoundException {
        when(userRepository.findUserById(validUserId)).thenReturn(testUser);

        Map<String, Object> result = userService.getUserById(validUserId);

        assertNotNull(result);
        assertEquals(validUserId, result.get("id"));
        assertEquals(firstName, result.get("firstname"));
        assertEquals(lastName, result.get("lastname"));

        verify(userRepository).findUserById(validUserId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("User not found")
      void testGetUserById_UserNotFound() throws UserNotFoundException {
        when(userRepository.findUserById(validUserId)).thenReturn(null);

        Map<String, Object> result = userService.getUserById(validUserId);

        assertNull(result);

        verify(userRepository).findUserById(validUserId);
      }

      @Test
      @DisplayName("Repository exception")
      void testGetUserById_UserNotFoundException() throws UserNotFoundException {
        when(userRepository.findUserById(validUserId)).thenThrow(new UserNotFoundException("User not found"));

        Map<String, Object> result = userService.getUserById(validUserId);

        assertNull(result);

        verify(userRepository).findUserById(validUserId);
      }
    }
  }
}
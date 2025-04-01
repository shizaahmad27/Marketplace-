package no.ntnu.aganBackend.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.crypto.password.PasswordEncoder;


@ExtendWith(MockitoExtension.class)
class UserAuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserAuthService userAuthService;

    private final String FIRSTNAME = "John";
    private final String LASTNAME = "Doe";
    private final String USERNAME = "johndoe";
    private final String EMAIL = "john@example.com";
    private final String PASSWORD = "password123";
    private final String HASHED_PASSWORD = "hashedPassword123";
    private final Role ROLE = Role.USER;

    @BeforeEach
    void setUp() {
        userAuthService = new UserAuthService(userRepository, passwordEncoder);
    }

    @Nested
    @DisplayName("registerUser Tests")
    class RegisterUserTests {

        @Test
        @DisplayName("Positive: successfully registers new user")
        void registerUserSuccessfully() {
            // Arrange
            when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(passwordEncoder.encode(PASSWORD)).thenReturn(HASHED_PASSWORD);
            when(userRepository.saveUser(any(User.class))).thenReturn(1L);

            // Act & Assert
            assertDoesNotThrow(() ->
                    userAuthService.registerUser(FIRSTNAME, LASTNAME, USERNAME, PASSWORD, EMAIL, ROLE)
            );

            // Capture and verify the user object passed to saveUser
            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).saveUser(userCaptor.capture());

            User capturedUser = userCaptor.getValue();
            assertEquals(FIRSTNAME, capturedUser.getFirstname());
            assertEquals(LASTNAME, capturedUser.getLastname());
            assertEquals(USERNAME, capturedUser.getUsername());
            assertEquals(HASHED_PASSWORD, capturedUser.getPassword());  // this is the encoded one
            assertEquals(EMAIL, capturedUser.getEmail());
            assertEquals(ROLE, capturedUser.getRole());
            assertEquals(1L, capturedUser.getId());

            // Verify the correct methods were called
            verify(userRepository, times(1)).existsByEmail(EMAIL);
            verify(passwordEncoder, times(1)).encode(PASSWORD);
            verify(userRepository, times(1)).saveUser(any(User.class));
        }

        @Test
        @DisplayName("Negative: email already exists")
        void emailAlreadyExists() {
            // Arrange
            when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

            // Act & Assert
            Exception exception = assertThrows(IllegalArgumentException.class, () ->
                    userAuthService.registerUser(FIRSTNAME, LASTNAME, USERNAME, PASSWORD, EMAIL, ROLE)
            );

            assertEquals("The email is already in use", exception.getMessage());
            verify(userRepository, times(1)).existsByEmail(EMAIL);
            verify(passwordEncoder, never()).encode(any());
            verify(userRepository, never()).saveUser(any());
        }

        @Test
        @DisplayName("Negative: user repository fails to save")
        void userRepositoryFailsToSave() {
            // Arrange
            when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(passwordEncoder.encode(PASSWORD)).thenReturn(HASHED_PASSWORD);
            when(userRepository.saveUser(any(User.class))).thenReturn(null);

            // Act & Assert
            Exception exception = assertThrows(IllegalStateException.class, () ->
                    userAuthService.registerUser(FIRSTNAME, LASTNAME, USERNAME, PASSWORD, EMAIL, ROLE)
            );

            assertEquals("User registration failed", exception.getMessage());
            verify(userRepository, times(1)).existsByEmail(EMAIL);
            verify(passwordEncoder, times(1)).encode(PASSWORD);
            verify(userRepository, times(1)).saveUser(any(User.class));
        }

        @Test
        @DisplayName("Positive: registers admin user successfully")
        void registerAdminUserSuccessfully() {
            // Arrange
            Role adminRole = Role.ADMIN;
            when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(passwordEncoder.encode(PASSWORD)).thenReturn(HASHED_PASSWORD);
            when(userRepository.saveUser(any(User.class))).thenReturn(1L);

            // Act & Assert
            assertDoesNotThrow(() ->
                    userAuthService.registerUser(FIRSTNAME, LASTNAME, USERNAME, PASSWORD, EMAIL, adminRole)
            );

            // Capture and verify the user object
            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).saveUser(userCaptor.capture());

            User capturedUser = userCaptor.getValue();
            assertEquals(adminRole, capturedUser.getRole());
        }
    }

    @Nested
    @DisplayName("existsByEmail Tests")
    class ExistsByEmailTests {

        @Test
        @DisplayName("Positive: does not throw when email doesn't exist")
        void emailDoesNotExist() {
            // Arrange
            when(userRepository.existsByEmail(EMAIL)).thenReturn(false);

            // Act & Assert
            assertDoesNotThrow(() -> {
                // Use reflection to access private method
                java.lang.reflect.Method method = UserAuthService.class.getDeclaredMethod("existsByEmail", String.class);
                method.setAccessible(true);
                method.invoke(userAuthService, EMAIL);
            });

            verify(userRepository, times(1)).existsByEmail(EMAIL);
        }

        @Test
        @DisplayName("Negative: throws when email already exists")
        void shouldThrowExceptionWhenEmailAlreadyExists() {
            // Arrange
            when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userAuthService.registerUser(FIRSTNAME, LASTNAME, USERNAME, PASSWORD, EMAIL, ROLE)
            );

            assertEquals("The email is already in use", exception.getMessage());
            verify(userRepository, times(1)).existsByEmail(EMAIL);
        }
    }
}

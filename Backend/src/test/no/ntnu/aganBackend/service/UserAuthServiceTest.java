package no.ntnu.aganBackend.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.repository.UserRepository;
import no.ntnu.aganBackend.service.UserAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
public class UserAuthServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  private UserAuthService userAuthService;

  @BeforeEach
  public void setUp() {
    userAuthService = new UserAuthService(userRepository, passwordEncoder);
  }

  @Test
  public void testRegisterUser_Success() {
    String firstname = "John";
    String lastname = "Doe";
    String username = "johndoe";
    String email = "john@example.com";
    String password = "password";
    Role role = Role.USER;

    when(userRepository.existsByEmail(email)).thenReturn(false);
    when(passwordEncoder.encode(password)).thenReturn("hashedPassword");
    when(userRepository.saveUser(any(User.class))).thenReturn(1L);

    assertDoesNotThrow(() ->
            userAuthService.registerUser(firstname, lastname, username, email, password, role)
    );

    verify(userRepository, times(1)).saveUser(any(User.class));
  }

  @Test
  public void testRegisterUser_EmailAlreadyExists() {
    String email = "existing@example.com";
    when(userRepository.existsByEmail(email)).thenReturn(true);

    Exception exception = assertThrows(IllegalArgumentException.class, () ->
            userAuthService.registerUser("Jane", "Doe", "janedoe", email, "password", Role.USER)
    );

    assertEquals("The email is already in use", exception.getMessage());
  }
}


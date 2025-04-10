package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Role;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private CustomUserDetailsService customUserDetailsService;

  private User testUser;
  private final String validEmail = "test@example.com";
  private final String validPassword = "password123";

  @BeforeEach
  void setUp() {
    // Set up test user
    testUser = new User();
    testUser.setId(1L);
    testUser.setEmail(validEmail);
    testUser.setPassword(validPassword);
    testUser.setUsername("testuser");
    testUser.setRole(Role.USER);
  }

  @Test
  void testLoadUserByUsername_Success() throws UserNotFoundException {
    // Arrange
    when(userRepository.findUserByEmail(validEmail)).thenReturn(testUser);

    // Act
    UserDetails userDetails = customUserDetailsService.loadUserByUsername(validEmail);

    // Assert
    assertNotNull(userDetails);
    assertEquals(validEmail, userDetails.getUsername());
    assertEquals(validPassword, userDetails.getPassword());
    assertTrue(userDetails.isEnabled());
    assertTrue(userDetails.isAccountNonExpired());
    assertTrue(userDetails.isAccountNonLocked());
    assertTrue(userDetails.isCredentialsNonExpired());

    // Verify authorities
    Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
    assertEquals(1, authorities.size());
    assertTrue(authorities.stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));

    // Verify repository call
    verify(userRepository).findUserByEmail(validEmail);
  }

  @Test
  void testLoadUserByUsername_AdminRole() throws UserNotFoundException {
    // Arrange
    testUser.setRole(Role.ADMIN);
    when(userRepository.findUserByEmail(validEmail)).thenReturn(testUser);

    // Act
    UserDetails userDetails = customUserDetailsService.loadUserByUsername(validEmail);

    // Assert
    assertNotNull(userDetails);
    Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
    assertEquals(1, authorities.size());
    assertTrue(authorities.stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
  }

  @Test
  void testLoadUserByUsername_UserNotFound() throws UserNotFoundException {
    // Arrange
    when(userRepository.findUserByEmail(validEmail)).thenThrow(new UserNotFoundException("User not found"));

    // Act
    UserDetails userDetails = customUserDetailsService.loadUserByUsername(validEmail);

    // Assert
    assertNull(userDetails);
    verify(userRepository).findUserByEmail(validEmail);
  }

  @Test
  void testLoadUserByUsername_NullEmail() throws UserNotFoundException {
    // Arrange
    when(userRepository.findUserByEmail(null)).thenThrow(new UserNotFoundException("User not found"));

    // Act
    UserDetails userDetails = customUserDetailsService.loadUserByUsername(null);

    // Assert
    assertNull(userDetails);
    verify(userRepository).findUserByEmail(null);
  }
}
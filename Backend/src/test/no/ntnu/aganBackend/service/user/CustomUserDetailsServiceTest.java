package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.model.enums.Role;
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
    testUser = new User();
    testUser.setId(1L);
    testUser.setEmail(validEmail);
    testUser.setPassword(validPassword);
    testUser.setUsername("testuser");
    testUser.setRole(Role.USER);
  }

  @Nested
  @DisplayName("LoadUserByUsername Tests")
  class LoadUserByUsernameTests {

    @Nested
    @DisplayName("Positive scenarios")
    class Positive {
      @Test
      @DisplayName("Success for normal user")
      void testLoadUserByUsername_Success() throws UserNotFoundException {
        when(userRepository.findUserByEmail(validEmail)).thenReturn(testUser);

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(validEmail);

        assertNotNull(userDetails);
        assertEquals(validEmail, userDetails.getUsername());
        assertEquals(validPassword, userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());

        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));

        verify(userRepository).findUserByEmail(validEmail);
      }

      @Test
      @DisplayName("Success for admin role")
      void testLoadUserByUsername_AdminRole() throws UserNotFoundException {
        testUser.setRole(Role.ADMIN);
        when(userRepository.findUserByEmail(validEmail)).thenReturn(testUser);

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(validEmail);

        assertNotNull(userDetails);
        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
      }
    }

    @Nested
    @DisplayName("Negative scenarios")
    class Negative {
      @Test
      @DisplayName("User not found")
      void testLoadUserByUsername_UserNotFound() throws UserNotFoundException {
        when(userRepository.findUserByEmail(validEmail))
                .thenThrow(new UserNotFoundException("User not found"));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(validEmail);

        assertNull(userDetails);
        verify(userRepository).findUserByEmail(validEmail);
      }

      @Test
      @DisplayName("Null email provided")
      void testLoadUserByUsername_NullEmail() throws UserNotFoundException {
        when(userRepository.findUserByEmail(null))
                .thenThrow(new UserNotFoundException("User not found"));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername(null);

        assertNull(userDetails);
        verify(userRepository).findUserByEmail(null);
      }
    }
  }
}

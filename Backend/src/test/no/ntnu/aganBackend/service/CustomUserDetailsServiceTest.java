package no.ntnu.aganBackend.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import no.ntnu.aganBackend.model.Role;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.repository.UserRepository;
import no.ntnu.aganBackend.service.CustomUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

  @Mock
  private UserRepository userRepository;

  private CustomUserDetailsService customUserDetailsService;

  @BeforeEach
  public void setUp() {
    customUserDetailsService = new CustomUserDetailsService(userRepository);
  }

  @Test
  public void testLoadUserByUsername_Success() {
    String email =  "user@example.com";
    User user = new User(1L, "First", "Last", "username", "hashedPassword" ,email, Role.USER);
    when(userRepository.findUserByEmail(email)).thenReturn(user);

    UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
    assertNotNull(userDetails);
    assertEquals(email, userDetails.getUsername());
    assertTrue(userDetails.getAuthorities().stream().anyMatch(
            auth -> auth.getAuthority().equals("ROLE_USER")
    ));
  }

  @Test
  public void testLoadUserByUsername_UserNotFound() {
    String email = "notfound@example.com";
    when(userRepository.findUserByEmail(email)).thenReturn(null);

    assertThrows(UsernameNotFoundException.class, () ->
            customUserDetailsService.loadUserByUsername(email)
    );
  }
}

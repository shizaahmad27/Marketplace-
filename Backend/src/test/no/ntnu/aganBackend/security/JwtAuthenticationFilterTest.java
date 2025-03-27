package no.ntnu.aganBackend.security;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import no.ntnu.aganBackend.security.JwtAuthenticationFilter;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
public class JwtAuthenticationFilterTest {

  @Mock
  private JwtTokenUtil jwtTokenUtil;

  @Mock
  private UserDetailsService userDetailsService;

  private JwtAuthenticationFilter filter;

  @BeforeEach
  public void setUp() {
    filter = new JwtAuthenticationFilter(jwtTokenUtil, userDetailsService);
    SecurityContextHolder.clearContext();
  }

  @Test
  public void testDoFilterInternal_WithValidToken() throws ServletException, IOException {
    String token = "validToken";
    String email = "user@example.com";

    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("Authorization", "Bearer " + token);
    MockHttpServletResponse response = new MockHttpServletResponse();

    FilterChain chain = mock(FilterChain.class);
    UserDetails userDetails = mock(UserDetails.class);

    when(jwtTokenUtil.getEmailFromToken(token)).thenReturn(email);
    when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);
    when(jwtTokenUtil.validateToken(token, userDetails)).thenReturn(true);

    filter.doFilterInternal(request, response, chain);

    assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    verify(chain, times(1)).doFilter(request, response);
  }

  @Test
  public void testDoFilterInternal_WithNoAuthorizationHeader() throws ServletException, IOException {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain chain = mock(FilterChain.class);

    filter.doFilterInternal(request, response, chain);

    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verify(chain, times(1)).doFilter(request, response);
  }
}

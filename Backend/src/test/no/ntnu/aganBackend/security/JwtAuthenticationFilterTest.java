package no.ntnu.aganBackend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

  @Mock
  private JwtTokenUtil jwtTokenUtil;

  @Mock
  private UserDetailsService userDetailsService;

  @Mock
  private HttpServletRequest request;

  @Mock
  private HttpServletResponse response;

  @Mock
  private FilterChain filterChain;

  @Mock
  private UserDetails userDetails;

  @Mock
  private SecurityContext securityContext;

  private JwtAuthenticationFilter jwtAuthenticationFilter;

  private static final String VALID_TOKEN = "valid_token";
  private static final String VALID_EMAIL = "user@example.com";
  private static final String AUTHORIZATION_HEADER = "Authorization";
  private static final String BEARER_PREFIX = "Bearer ";

  @BeforeEach
  void setUp() {
    jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtTokenUtil, userDetailsService);
    SecurityContextHolder.setContext(securityContext);
  }

  @Test
  void testDoFilterInternal_LoginEndpoint_SkipsJwtValidation() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/auth/login");

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(jwtTokenUtil, userDetailsService);
  }

  @Test
  void testDoFilterInternal_SignInEndpoint_SkipsJwtValidation() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/auth/signIn");

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(jwtTokenUtil, userDetailsService);
  }

  @Test
  void testDoFilterInternal_WebSocketEndpoint_SkipsJwtValidation() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/ws/endpoint");

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(jwtTokenUtil, userDetailsService);
  }

  @Test
  void testDoFilterInternal_ProtectedEndpoint_NoAuthorizationHeader() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/protected");
    when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(null);

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(jwtTokenUtil, userDetailsService);
  }

  @Test
  void testDoFilterInternal_ProtectedEndpoint_InvalidAuthorizationHeader() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/protected");
    when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn("InvalidHeader");

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(jwtTokenUtil, userDetailsService);
  }

  @Test
  void testDoFilterInternal_ProtectedEndpoint_ValidToken_NullEmail() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/protected");
    when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
    when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(null);

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
    verifyNoInteractions(userDetailsService);
  }

  @Test
  void testDoFilterInternal_ProtectedEndpoint_ValidToken_ExistingAuthentication() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/protected");
    when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
    when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
    when(securityContext.getAuthentication()).thenReturn(mock(UsernamePasswordAuthenticationToken.class));

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
    verifyNoInteractions(userDetailsService);
  }

  @Test
  void testDoFilterInternal_ProtectedEndpoint_ValidToken_InvalidToken() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/protected");
    when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
    when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
    when(securityContext.getAuthentication()).thenReturn(null);
    when(userDetailsService.loadUserByUsername(VALID_EMAIL)).thenReturn(userDetails);
    when(jwtTokenUtil.validateToken(VALID_TOKEN, userDetails)).thenReturn(false);

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
    verify(userDetailsService).loadUserByUsername(VALID_EMAIL);
    verify(jwtTokenUtil).validateToken(VALID_TOKEN, userDetails);
    verify(securityContext, never()).setAuthentication(any());
  }

  @Test
  void testDoFilterInternal_ProtectedEndpoint_ValidToken_ValidToken() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/protected");
    when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
    when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
    when(securityContext.getAuthentication()).thenReturn(null);
    when(userDetailsService.loadUserByUsername(VALID_EMAIL)).thenReturn(userDetails);
    when(jwtTokenUtil.validateToken(VALID_TOKEN, userDetails)).thenReturn(true);

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
    verify(userDetailsService).loadUserByUsername(VALID_EMAIL);
    verify(jwtTokenUtil).validateToken(VALID_TOKEN, userDetails);
    verify(securityContext).setAuthentication(any(UsernamePasswordAuthenticationToken.class));
  }

  @Test
  void testDoFilterInternal_ProfileEndpoint_ValidToken() throws ServletException, IOException {
    // Arrange
    when(request.getRequestURI()).thenReturn("/api/auth/profile");
    when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
    when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
    when(securityContext.getAuthentication()).thenReturn(null);
    when(userDetailsService.loadUserByUsername(VALID_EMAIL)).thenReturn(userDetails);
    when(jwtTokenUtil.validateToken(VALID_TOKEN, userDetails)).thenReturn(true);

    // Act
    jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

    // Assert
    verify(filterChain).doFilter(request, response);
    verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
    verify(userDetailsService).loadUserByUsername(VALID_EMAIL);
    verify(jwtTokenUtil).validateToken(VALID_TOKEN, userDetails);
    verify(securityContext).setAuthentication(any(UsernamePasswordAuthenticationToken.class));
  }
}
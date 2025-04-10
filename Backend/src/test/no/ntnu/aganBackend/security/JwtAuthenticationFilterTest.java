package no.ntnu.aganBackend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
@DisplayName("JWT Authentication Filter Tests")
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

  @Nested
  @DisplayName("Exempt Endpoints Tests")
  class ExemptEndpointsTests {

    @Test
    @DisplayName("Positive: Login endpoint should skip JWT validation")
    void loginEndpointSkipsJwtValidation() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/auth/login");

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verifyNoInteractions(jwtTokenUtil, userDetailsService);
    }

    @Test
    @DisplayName("Positive: SignIn endpoint should skip JWT validation")
    void signInEndpointSkipsJwtValidation() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/auth/signIn");

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verifyNoInteractions(jwtTokenUtil, userDetailsService);
    }

    @Test
    @DisplayName("Positive: WebSocket endpoint should skip JWT validation")
    void webSocketEndpointSkipsJwtValidation() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/ws/endpoint");

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verifyNoInteractions(jwtTokenUtil, userDetailsService);
    }
  }

  @Nested
  @DisplayName("Invalid Auth Header Tests")
  class InvalidAuthHeaderTests {

    @Test
    @DisplayName("Negative: Protected endpoint with no authorization header")
    void protectedEndpointNoAuthorizationHeader() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/protected");
      when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(null);

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verifyNoInteractions(jwtTokenUtil, userDetailsService);
    }

    @Test
    @DisplayName("Negative: Protected endpoint with invalid authorization header format")
    void protectedEndpointInvalidAuthorizationHeader() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/protected");
      when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn("InvalidHeader");

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verifyNoInteractions(jwtTokenUtil, userDetailsService);
    }
  }

  @Nested
  @DisplayName("Token Validation Tests")
  class TokenValidationTests {

    @Test
    @DisplayName("Negative: Protected endpoint with token that returns null email")
    void protectedEndpointValidTokenNullEmail() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/protected");
      when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
      when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(null);

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
      verifyNoInteractions(userDetailsService);
    }

    @Test
    @DisplayName("Positive: Protected endpoint with token when authentication already exists")
    void protectedEndpointValidTokenExistingAuthentication() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/protected");
      when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
      when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
      when(securityContext.getAuthentication()).thenReturn(mock(UsernamePasswordAuthenticationToken.class));

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
      verifyNoInteractions(userDetailsService);
    }

    @Test
    @DisplayName("Negative: Protected endpoint with invalid token")
    void protectedEndpointInvalidToken() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/protected");
      when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
      when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
      when(securityContext.getAuthentication()).thenReturn(null);
      when(userDetailsService.loadUserByUsername(VALID_EMAIL)).thenReturn(userDetails);
      when(jwtTokenUtil.validateToken(VALID_TOKEN, userDetails)).thenReturn(false);

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
      verify(userDetailsService).loadUserByUsername(VALID_EMAIL);
      verify(jwtTokenUtil).validateToken(VALID_TOKEN, userDetails);
      verify(securityContext, never()).setAuthentication(any());
    }

    @Test
    @DisplayName("Positive: Protected endpoint with valid token")
    void protectedEndpointValidToken() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/protected");
      when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
      when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
      when(securityContext.getAuthentication()).thenReturn(null);
      when(userDetailsService.loadUserByUsername(VALID_EMAIL)).thenReturn(userDetails);
      when(jwtTokenUtil.validateToken(VALID_TOKEN, userDetails)).thenReturn(true);

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
      verify(userDetailsService).loadUserByUsername(VALID_EMAIL);
      verify(jwtTokenUtil).validateToken(VALID_TOKEN, userDetails);
      verify(securityContext).setAuthentication(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("Positive: Profile endpoint with valid token")
    void profileEndpointValidToken() throws ServletException, IOException {
      when(request.getRequestURI()).thenReturn("/api/auth/profile");
      when(request.getHeader(AUTHORIZATION_HEADER)).thenReturn(BEARER_PREFIX + VALID_TOKEN);
      when(jwtTokenUtil.getEmailFromToken(VALID_TOKEN)).thenReturn(VALID_EMAIL);
      when(securityContext.getAuthentication()).thenReturn(null);
      when(userDetailsService.loadUserByUsername(VALID_EMAIL)).thenReturn(userDetails);
      when(jwtTokenUtil.validateToken(VALID_TOKEN, userDetails)).thenReturn(true);

      jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

      verify(filterChain).doFilter(request, response);
      verify(jwtTokenUtil).getEmailFromToken(VALID_TOKEN);
      verify(userDetailsService).loadUserByUsername(VALID_EMAIL);
      verify(jwtTokenUtil).validateToken(VALID_TOKEN, userDetails);
      verify(securityContext).setAuthentication(any(UsernamePasswordAuthenticationToken.class));
    }
  }
}
// src/main/java/no/ntnu/aganBackend/security/JwtAuthenticationFilter.java
package no.ntnu.aganBackend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * <h3>JWT Authentication Filter</h3>
 *
 * Filter responsible for intercepting HTTP requests, validating JWT tokens,
 * and setting up authentication in the Spring Security context.
 *
 * This filter examines the Authorization header for JWT tokens, validates them,
 * and authenticates the user if the token is valid. Certain endpoints like login
 * and WebSocket connections are exempted from this authentication check.
 *
 * @see org.springframework.web.filter.OncePerRequestFilter
 * @see no.ntnu.aganBackend.utils.JwtTokenUtil
 * @see org.springframework.security.core.userdetails.UserDetailsService
 */

public class JwtAuthenticationFilter extends OncePerRequestFilter {


  /**
   * Utility for JWT token operations like validation and extraction.
   */
  private final JwtTokenUtil jwtTokenUtil;

  /**
   * Service to load user details from the database.
   */
  private final UserDetailsService userDetailsService;


  /**
   * Constructs a JWT authentication filter with the necessary dependencies.
   *
   * @param jwtTokenUtil utility for JWT token operations
   * @param userDetailsService service to load user details
   */
  public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil, UserDetailsService userDetailsService) {
    this.jwtTokenUtil = jwtTokenUtil;
    this.userDetailsService = userDetailsService;
  }


  /**
   * Core filter method that intercepts HTTP requests and performs JWT authentication.
   * Skips authentication for login, sign-in, and WebSocket endpoints.
   * For authenticated paths, validates the JWT token from the Authorization header
   * and sets up the security context if the token is valid.
   *
   * @param request the HTTP request object
   * @param response the HTTP response object
   * @param filterChain the filter chain for executing subsequent filters
   * @throws ServletException if a servlet error occurs
   * @throws IOException if an I/O error occurs
   */

 @Override
 public void doFilterInternal(HttpServletRequest request,
                              HttpServletResponse response,
                              FilterChain filterChain)
         throws ServletException, IOException {

   String path = request.getRequestURI();
   if (path.equals("/api/auth/login") || path.equals("/api/auth/signIn") ||
       path.startsWith("/ws")) {
     filterChain.doFilter(request, response);
     return;
   }

   String header = request.getHeader("Authorization");
   if (header != null && header.startsWith("Bearer ")) {
     String token = header.substring(7);
     String email = jwtTokenUtil.getEmailFromToken(token);
     if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
       UserDetails userDetails = userDetailsService.loadUserByUsername(email);
       if (jwtTokenUtil.validateToken(token, userDetails)) {
         UsernamePasswordAuthenticationToken auth =
                 new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
         SecurityContextHolder.getContext().setAuthentication(auth);
       }
     }
   }
   filterChain.doFilter(request, response);
 }
}

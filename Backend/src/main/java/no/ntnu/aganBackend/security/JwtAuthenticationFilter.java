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

public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtTokenUtil jwtTokenUtil;
  private final UserDetailsService userDetailsService;

  public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil, UserDetailsService userDetailsService) {
    this.jwtTokenUtil = jwtTokenUtil;
    this.userDetailsService = userDetailsService;
  }

 @Override
 public void doFilterInternal(HttpServletRequest request,
                              HttpServletResponse response,
                              FilterChain filterChain)
         throws ServletException, IOException {

   String path = request.getRequestURI();
   // Skip JWT validation for login, signIn, and WebSocket endpoints
   if (path.equals("/api/auth/login") || path.equals("/api/auth/signIn") ||
       path.startsWith("/ws")) {
     filterChain.doFilter(request, response);
     return;
   }

   // Process JWT token for protected endpoints (including /api/auth/profile)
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

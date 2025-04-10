package no.ntnu.aganBackend.security;

import java.util.Arrays;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


/**
 * <h3>Security Configuration</h3>
 *
 * Configures Spring Security settings for the application, including URL access rules,
 * authentication filters, CORS configuration, and session management.
 *
 * This class sets up stateless authentication with JWT tokens and defines which endpoints
 * are publicly accessible and which require authentication.
 *
 * @see org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
 * @see org.springframework.context.annotation.Configuration
 * @see no.ntnu.aganBackend.security.JwtAuthenticationFilter
 */

@Configuration
@EnableWebSecurity
public class SecurityConfig {


  /**
   * Utility for JWT token operations like validation and extraction.
   */
  private final JwtTokenUtil jwtTokenUtil;

  /**
   * Service to load user details from the database.
   */
  private final UserDetailsService userDetailsService;

  /**
   * Constructs a security configuration with the necessary dependencies.
   *
   * @param jwtTokenUtil utility for JWT token operations
   * @param userDetailsService service to load user details
   */
  public SecurityConfig(JwtTokenUtil jwtTokenUtil, UserDetailsService userDetailsService) {
    this.jwtTokenUtil = jwtTokenUtil;
    this.userDetailsService = userDetailsService;
  }

  /**
   * Configures the security filter chain with URL access patterns, authentication filters,
   * CORS settings, and session management policy.
   *
   * @param http HttpSecurity object to configure
   * @return the configured SecurityFilterChain
   * @throws Exception if configuration fails
   */

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    JwtAuthenticationFilter jwtFilter =
            new JwtAuthenticationFilter(jwtTokenUtil, userDetailsService);

    http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(
                    session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/ws/**").permitAll()
                    .requestMatchers("/ws/info/**").permitAll()
                    .requestMatchers("/api/auth/login", "/api/auth/signIn").permitAll()
                    .requestMatchers("/api/auth/profile").authenticated()
                    .requestMatchers("/api/auth/**").authenticated()
                    .requestMatchers("/api/items").authenticated()
                    .requestMatchers("/api/items/**").authenticated()
                    .requestMatchers("/api/items/user/**").authenticated()
                    .requestMatchers("/api/items/update/**").authenticated()
                    .requestMatchers("/api/items/delete/**").authenticated()
                    .requestMatchers("/api/items/recommendations/**").authenticated()
                    .requestMatchers("/api/categories/**").authenticated()
                    .requestMatchers("/api/images/**").authenticated()
                    .requestMatchers("/api/user/**").authenticated()
                    .requestMatchers("/api/notifications/**").authenticated()
                    .requestMatchers("/api/bookmarks/**").authenticated()
                    .requestMatchers("/api/archive/**").authenticated()
                    .requestMatchers("/api/search/**").authenticated()
                    .requestMatchers("/api/ratings/**").authenticated()
                    .requestMatchers("/api/messages/**").authenticated()
                    .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList(
            "Authorization", "Content-Type", "X-Requested-With",
            "accept", "Origin", "Access-Control-Request-Method",
            "Access-Control-Request-Headers", "Sec-WebSocket-Protocol"
    ));
    configuration.setExposedHeaders(Arrays.asList("Sec-WebSocket-Accept"));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}

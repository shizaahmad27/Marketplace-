// src/main/java/no/ntnu/aganBackend/security/SecurityConfig.java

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

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtTokenUtil jwtTokenUtil;
  private final UserDetailsService userDetailsService;

  public SecurityConfig(JwtTokenUtil jwtTokenUtil, UserDetailsService userDetailsService) {
    this.jwtTokenUtil = jwtTokenUtil;
    this.userDetailsService = userDetailsService;
  }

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
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/items").permitAll()
                    .requestMatchers("/api/items/**").permitAll()
                    .requestMatchers("/api/items/user/**").permitAll()
                    .requestMatchers("/api/items/update/**").permitAll()
                    .requestMatchers("/api/items/delete/**").permitAll()
                    .requestMatchers("/api/items/recommendations/**").permitAll()
                    .requestMatchers("/api/categories/**").permitAll()
                    .requestMatchers("/api/images/**").permitAll()
                    .requestMatchers("/api/user/**").permitAll()
                    .requestMatchers("/api/notifications/**").permitAll()
                    .requestMatchers("/api/bookmarks/**").permitAll()
                    .requestMatchers("/api/archive/**").permitAll()
                    .requestMatchers("/api/search/**").permitAll()
                    .requestMatchers("/api/ratings/**").permitAll()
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

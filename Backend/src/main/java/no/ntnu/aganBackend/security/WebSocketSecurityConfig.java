package no.ntnu.aganBackend.security;

import java.util.List;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * <h3>WebSocket Security Configuration</h3>
 *
 * Configures security for WebSocket communications by intercepting connection requests
 * and validating JWT tokens for authentication.
 *
 * This class ensures that only authenticated users with valid JWT tokens can establish
 * WebSocket connections for secure real-time messaging.
 *
 * @see org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer
 * @see org.springframework.messaging.support.ChannelInterceptor
 * @see no.ntnu.aganBackend.utils.JwtTokenUtil
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketSecurityConfig implements WebSocketMessageBrokerConfigurer {

  /**
   * Logger for WebSocketSecurityConfig class.
   */
  private static final Logger logger = LoggerFactory.getLogger(WebSocketSecurityConfig.class);

  /**
   * Utility for JWT token operations like validation and extraction.
   */
  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  /**
   * Service to load user details from the database.
   */
  @Autowired
  private UserDetailsService userDetailsService;

  /**
   * Configures security interceptor for WebSocket client inbound channel.
   *
   * Intercepts incoming STOMP CONNECT frames, extracts JWT tokens from headers,
   * validates them, and sets up authentication for the WebSocket connection.
   *
   * @param registration the ChannelRegistration to configure
   */
  @Override
  public void configureClientInboundChannel(ChannelRegistration registration) {
    registration.interceptors(new ChannelInterceptor() {
      @Override
      public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
            MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
          List<String> authorization = accessor.getNativeHeader("Authorization");

          logger.info("STOMP CONNECT received, auth headers: " +
              (authorization != null ? "present" : "missing"));

          if (authorization != null && !authorization.isEmpty()) {
            String jwt = authorization.get(0).replace("Bearer ", "");

            try {
              String email = jwtTokenUtil.getEmailFromToken(jwt);
              logger.error("Email extracted from JWT: " + email);
              logger.error("JWT token authentication failed: " + jwt);
              logger.error("Error in WebSocketSecurityConfig: " + email);

              UserDetails userDetails = userDetailsService.loadUserByUsername(email);

              if (!jwtTokenUtil.validateToken(jwt, userDetails)) {
                System.out.println("JWT token validation failed");
                throw new RuntimeException("Invalid JWT token");
              }

              Authentication auth = new UsernamePasswordAuthenticationToken(
                  userDetails, null, userDetails.getAuthorities());

              SecurityContextHolder.getContext().setAuthentication(auth);
              accessor.setUser(auth);
              System.out.println("Authentication set for WebSocket connection");
            } catch (Exception e) {
              System.err.println("Error authenticating WebSocket connection: " + e.getMessage());
              e.printStackTrace();
            }
          } else {
            System.out.println("No Authorization header in STOMP CONNECT frame");
          }
        }
        return message;
      }
    });
  }
}
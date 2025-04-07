package no.ntnu.aganBackend.security;

import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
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
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;

import java.util.List;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

  private static final Logger logger = LoggerFactory.getLogger(WebSocketConfig.class);

  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  @Autowired
  private UserDetailsService userDetailsService;

  @Override
  public void configureMessageBroker(MessageBrokerRegistry config) {
    // Enable a simple memory-based message broker to send messages to clients
    config.enableSimpleBroker("/topic", "/queue");

    // Set prefix for messages from clients to application
    config.setApplicationDestinationPrefixes("/app");

    // Set prefix for user-specific messages
    config.setUserDestinationPrefix("/user");
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    // Register STOMP endpoints where clients will connect
    registry.addEndpoint("/ws")
        .setAllowedOrigins("http://localhost:5173") // Be specific with origins
        .withSockJS()
        .setSessionCookieNeeded(false); // Try this if session issues
  }

  @Override
  public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
    registration.setMessageSizeLimit(128 * 1024);
    registration.setSendBufferSizeLimit(512 * 1024);
    registration.setSendTimeLimit(20000);
  }

  @Override
  public void configureClientInboundChannel(ChannelRegistration registration) {
    registration.interceptors(new ChannelInterceptor() {
      @Override
      public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
          // Extract auth header
          List<String> authorization = accessor.getNativeHeader("Authorization");

          logger.info("STOMP CONNECT received, auth headers: " + (authorization != null ? "present" : "missing"));

          if (authorization != null && !authorization.isEmpty()) {
            String jwt = authorization.get(0).replace("Bearer ", "");

            try {
              // Get email from token
              String email = jwtTokenUtil.getEmailFromToken(jwt);
              logger.info("Email extracted from JWT: " + email);

              // Load user details
              UserDetails userDetails = userDetailsService.loadUserByUsername(email);

              // Validate token against user details
              if (!jwtTokenUtil.validateToken(jwt, userDetails)) {
                logger.warn("JWT token validation failed for user: " + email);
                // We don't throw exception here as that would break the connection
                // Instead, we'll let the connection proceed but without authentication
              } else {
                // Create authentication
                Authentication auth = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(auth);
                accessor.setUser(auth);
                logger.info("Authentication set for WebSocket connection for user: " + email);
              }
            } catch (Exception e) {
              logger.error("Error authenticating WebSocket connection: " + e.getMessage());
              // Log detailed error for troubleshooting but don't print full stack trace in production
              if (logger.isDebugEnabled()) {
                e.printStackTrace();
              }
              // We'll continue without authentication rather than dropping the connection
            }
          } else {
            logger.info("No Authorization header in STOMP CONNECT frame - proceeding without authentication");
          }
        }
        return message;
      }
    });
  }
}
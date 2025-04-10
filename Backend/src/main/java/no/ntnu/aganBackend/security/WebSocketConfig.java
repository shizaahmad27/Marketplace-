package no.ntnu.aganBackend.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * <h3>WebSocket Configuration</h3>
 *
 * Configures WebSocket communication for real-time messaging between client and server.
 * Sets up STOMP endpoints, message broker destinations, and application prefixes.
 *
 * This configuration enables bi-directional communication through WebSockets for features
 * like real-time notifications and messaging.
 *
 * @see org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker
 * @see org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer
 * @see org.springframework.context.annotation.Configuration
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

  /**
   * Configures the message broker for WebSocket communication.
   *
   * Sets up destination prefixes for messages:
   * - "/topic" and "/queue" for broker destinations (server-to-client)
   * - "/app" for application destinations (client-to-server)
   * - "/user" for user-specific destinations
   *
   * @param registry the MessageBrokerRegistry to configure
   */
  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    registry.enableSimpleBroker("/topic", "/queue");
    registry.setApplicationDestinationPrefixes("/app");
    registry.setUserDestinationPrefix("/user");
  }

  /**
   * Registers STOMP endpoints for WebSocket connections.
   *
   * Configures the "/ws" endpoint with SockJS fallback support and
   * sets CORS allowed origins to permit connections from the frontend application.
   *
   * @param registry the StompEndpointRegistry to configure
   */
  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry.addEndpoint("/ws")
        .setAllowedOrigins("http://localhost:5173")
        .withSockJS();
  }
}
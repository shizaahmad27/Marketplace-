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
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;


@Configuration
@EnableWebSocketMessageBroker
public class WebSocketSecurityConfig implements WebSocketMessageBrokerConfigurer {

  private static final Logger logger = LoggerFactory.getLogger(WebSocketSecurityConfig.class);


  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  @Autowired
  private UserDetailsService userDetailsService;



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
                          logger.error("Email extracted from JWT: " + email);
                           logger.error("JWT token atuthentication failed: " + jwt);
                          logger.error("Error in WebSocketSecurityConfig: " + email);

                          // Load user details
                          UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                          // Validate token against user details
                          if (!jwtTokenUtil.validateToken(jwt, userDetails)) {
                              System.out.println("JWT token validation failed");
                              throw new RuntimeException("Invalid JWT token");
                          }

                          // Create authentication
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
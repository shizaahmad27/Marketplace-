package no.ntnu.aganBackend.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenUtilTest {
  private JwtTokenUtil jwtTokenUtil;

  @BeforeEach
  public void setUp() {
    jwtTokenUtil = new JwtTokenUtil();
    ReflectionTestUtils.setField(jwtTokenUtil, "secret", "testSecretKey01234567890123456789testSecretKey01234567890123456789");
  }

  @Test
  public void testGenerateAndValidateToken() {
    UserDetails userDetails = User.builder()
            .username("test@example.com")
            .password("password")
            .roles("USER")
            .build();
    String token = jwtTokenUtil.generateToken(userDetails);
    assertNotNull(token);
    // Validate token using the same userDetails.
    assertTrue(jwtTokenUtil.validateToken(token, userDetails));
    // Test extraction of email.
    assertEquals("test@example.com", jwtTokenUtil.getEmailFromToken(token));
  }

  @Test
  public void testValidateTokenWithoutUserDetails() {
    UserDetails userDetails = User.builder()
            .username("test@example.com")
            .password("password")
            .roles("USER")
            .build();
    String token = jwtTokenUtil.generateToken(userDetails);
    assertTrue(jwtTokenUtil.validateToken(token, null));
  }
}

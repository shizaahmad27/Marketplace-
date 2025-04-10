package no.ntnu.aganBackend.utils;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JWT Token Utility Tests")
public class JwtTokenUtilTest {
  private JwtTokenUtil jwtTokenUtil;
  private UserDetails userDetails;

  @BeforeEach
  public void setUp() {
    jwtTokenUtil = new JwtTokenUtil();
    ReflectionTestUtils.setField(jwtTokenUtil, "secret", "testSecretKey01234567890123456789testSecretKey01234567890123456789");

    userDetails = User.builder()
            .username("test@example.com")
            .password("password")
            .roles("USER")
            .build();
  }

  @Nested
  @DisplayName("Positive scenarios")
  class PositiveScenarios {

    @Test
    @DisplayName("Generate token and validate with user details")
    public void testGenerateAndValidateToken() {
      String token = jwtTokenUtil.generateToken(userDetails);
      assertNotNull(token);
      assertTrue(jwtTokenUtil.validateToken(token, userDetails));
      assertEquals("test@example.com", jwtTokenUtil.getEmailFromToken(token));
    }

    @Test
    @DisplayName("Validate token without user details")
    public void testValidateTokenWithoutUserDetails() {
      String token = jwtTokenUtil.generateToken(userDetails);
      assertTrue(jwtTokenUtil.validateToken(token, null));
    }

    @Test
    @DisplayName("Extract claims from token")
    public void testExtractClaimsFromToken() {
      String token = jwtTokenUtil.generateToken(userDetails);
      assertEquals("test@example.com", jwtTokenUtil.getEmailFromToken(token));

      // Verify expiration date is in the future
      Date expiration = jwtTokenUtil.getExpirationDateFromToken(token);
      assertTrue(expiration.after(new Date()));

      // Verify roles are stored in the token
      @SuppressWarnings("unchecked")
      List<String> roles = jwtTokenUtil.getClaimFromToken(token, claims ->
          (List<String>) claims.get("roles"));
      assertNotNull(roles);
      assertEquals(1, roles.size());
      assertEquals("ROLE_USER", roles.get(0));
    }
  }

  @Nested
  @DisplayName("Negative scenarios")
  class NegativeScenarios {

    @Test
    @DisplayName("Validation fails with wrong user")
    public void testValidationFailsWithWrongUser() {
      String token = jwtTokenUtil.generateToken(userDetails);

      UserDetails wrongUser = User.builder()
              .username("wrong@example.com")
              .password("password")
              .roles("USER")
              .build();

      assertFalse(jwtTokenUtil.validateToken(token, wrongUser));
    }

    @Test
    @DisplayName("Validation fails with tampered token")
    public void testValidationFailsWithTamperedToken() {
      String token = jwtTokenUtil.generateToken(userDetails);
      String tamperedToken = token.substring(0, token.length() - 5) + "12345";

      assertThrows(SignatureException.class, () ->
              jwtTokenUtil.validateToken(tamperedToken, userDetails));
    }

    @Test
    @DisplayName("Validation fails with malformed token")
    public void testValidationFailsWithMalformedToken() {
      assertThrows(MalformedJwtException.class, () ->
              jwtTokenUtil.validateToken("invalid.token.string", userDetails));
    }

  }
}
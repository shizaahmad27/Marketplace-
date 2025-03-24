package no.ntnu.aganBackend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The type Jwt token util.
 */
@Component
public class JwtTokenUtil {

  private static final long JWT_TOKEN_VALIDITY = 5 * 60 * 60 * 1000;

  @Value("${jwt.secret:defaultSecretKey012345678901234567890123456789}")
  private String secret;

  private Key getSigningKey() {
    byte[] keyBytes = secret.getBytes();
    return Keys.hmacShaKeyFor(keyBytes);
  }

  /**
   * Gets email from token.
   *
   * @param token the token
   * @return the email from token
   */
  public String getEmailFromToken(String token) {
    return getClaimFromToken(token, Claims::getSubject);
  }

  /**
   * Gets expiration date from token.
   *
   * @param token the token
   * @return the expiration date from token
   */
  public Date getExpirationDateFromToken(String token) {
    return getClaimFromToken(token, Claims::getExpiration);
  }

  /**
   * Gets claim from token.
   *
   * @param <T>            the type parameter
   * @param token          the token
   * @param claimsResolver the claims resolver
   * @return the claim from token
   */
  public <T> T getClaimFromToken(String token, java.util.function.Function<Claims, T> claimsResolver) {
    final Claims claims = getAllClaimsFromToken(token);
    return claimsResolver.apply(claims);
  }

  /**
   * Gets all claims from token.
   *
   * @param token the token
   * @return the all claims from token
   */

  private Claims getAllClaimsFromToken(String token) {
    return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
  }

  private Boolean isTokenExpired(String token) {
    final Date expiration = getExpirationDateFromToken(token);
    return expiration.before(new Date());
  }

  /**
   * Generate token string.
   *
   * @param userDetails the user details
   * @return the string
   */

  public String generateToken(UserDetails userDetails) {
    Map<String, Object> claims = new HashMap<>();
    List<String> roles = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());
    claims.put("roles", roles);
    return doGenerateToken(claims, userDetails.getUsername());
  }

  /**
   * Do generate token string.
   *
   * @param claims  the claims
   * @param subject the subject
   * @return the string
   */

  private String doGenerateToken(Map<String, Object> claims, String subject) {
    return Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY))
            .signWith(getSigningKey(), SignatureAlgorithm.HS512)
            .compact();
  }

  /**
   * Validate token boolean.
   *
   * @param token       the token
   * @param userDetails the user details
   * @return the boolean
   */
// Validate token by comparing the email from the token with that in UserDetails and checking expiration.
  public Boolean validateToken(String token, UserDetails userDetails) {
    final String email = getEmailFromToken(token);
    if (userDetails == null) {
      return !isTokenExpired(token);
    }
    return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
  }
}

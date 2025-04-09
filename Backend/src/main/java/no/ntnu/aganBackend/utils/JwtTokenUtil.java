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
     * <h3>JwtTokenUtil</h3>
     * <p>Utility class for JWT (JSON Web Token) operations.</p>
     *
     * <p>This utility provides methods for creating, validating, and extracting information
     * from JWT tokens used for authentication and authorization in the system.</p>
     *
     * Responsibility: Manages the creation and validation of JWT tokens for secure
     * user authentication and session management.
     *
     * @see org.springframework.security.core.userdetails.UserDetails
     * @see no.ntnu.aganBackend.service.user.UserAuthService
     * @see no.ntnu.aganBackend.service.user.CustomUserDetailsService
     */
    @Component
    public class JwtTokenUtil {

      /**
       * Token validity period in milliseconds.
       * Current setting: 5 hours.
       */
      private static final long JWT_TOKEN_VALIDITY = 5 * 60 * 60 * 1000;

      /**
       * Secret key for token signing.
       * Injected from application properties with a default value if not specified.
       */
      @Value("${jwt.secret:defaultSecretKey012345678901234567890123456789}")
      private String secret;

      /**
       * Creates a signing key from the configured secret.
       *
       * @return a key suitable for HMAC-SHA algorithms
       */
      private Key getSigningKey() {
        byte[] keyBytes = secret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
      }

      /**
       * Extracts the email (subject) from a JWT token.
       *
       * @param token the JWT token
       * @return the email address stored in the token subject
       */
      public String getEmailFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
      }

      /**
       * Extracts the expiration date from a JWT token.
       *
       * @param token the JWT token
       * @return the date when the token expires
       */
      public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
      }

      /**
       * Generic method to extract a specific claim from a JWT token.
       *
       * @param <T>            the type of the claim to extract
       * @param token          the JWT token
       * @param claimsResolver function to extract the desired claim
       * @return the value of the specified claim
       */
      public <T> T getClaimFromToken(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
      }

      /**
       * Extracts all claims from a JWT token.
       *
       * @param token the JWT token
       * @return all claims contained in the token
       */
      private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
      }

      /**
       * Checks if a JWT token has expired.
       *
       * @param token the JWT token
       * @return true if the token has expired, false otherwise
       */
      private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
      }

      /**
       * Generates a JWT token for a user.
       *
       * @param userDetails the Spring Security UserDetails containing user information
       * @return a JWT token string with embedded user details and roles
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
       * Performs the actual token generation with the specified claims and subject.
       *
       * @param claims  additional information to store in the token
       * @param subject the token subject (typically the user's email)
       * @return the complete JWT token string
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
       * Validates a JWT token against user details.
       *
       * <p>Verifies that the token belongs to the specified user and has not expired.
       * If userDetails is null, only checks if the token has not expired.</p>
       *
       * @param token       the JWT token to validate
       * @param userDetails the user details to validate against, can be null
       * @return true if the token is valid, false otherwise
       */
      public Boolean validateToken(String token, UserDetails userDetails) {
        final String email = getEmailFromToken(token);
        if (userDetails == null) {
          return !isTokenExpired(token);
        }
        return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
      }
    }
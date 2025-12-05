package src.main.java.com.cherrysigma.practise.util;

import src.main.java.com.cherrysigma.practise.exception.BusinessException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtUtil {

    // Using a secure key generation method
    private static final String SECRET = "this_is_a_very_secure_key_that_should_be_at_least_256_bits_long_1145141919810";
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET.getBytes());
    private static final long DEFAULT_EXPIRATION = 24 * 60 * 60 * 1000; // 24 hours

    public static String generateToken(Integer userId, String username, String role, Long expiration) {
        Date now = new Date();
        Long expirationTime = expiration != null ? expiration : DEFAULT_EXPIRATION;
        Date expiryDate = new Date(now.getTime() + expirationTime);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SECRET_KEY)
                .compact();
    }
    public static Integer getUserIdFromToken(String token) {
        try {
            // Use the existing validateToken method to parse the token
            Claims claims = validateToken(token);
            return claims.getUserId();
        } catch (Exception e) {
            // Return null or throw exception based on your error handling strategy
            return null;
        }
    }
    public static Claims validateToken(String token) {
        try {
            io.jsonwebtoken.Claims jwtClaims = Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Claims claims = new Claims();
            claims.setUserId(Integer.parseInt(jwtClaims.get("userId").toString()));
            claims.setUsername((String) jwtClaims.get("username"));
            claims.setRole((String) jwtClaims.get("role"));

            return claims;
        } catch (Exception e) {
            throw new BusinessException("Invalid or expired token");
        }
    }
    public static String getRoleFromToken(String token) {
        try {
            // Parse the token and extract the "role" claim
            return Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .get("role", String.class);
        } catch (Exception e) {
            System.out.println(e);
            throw new BusinessException("Invalid or expired token");
        }
    }
    public static String getUsernameFromToken(String token) {
        try {
            Claims claims = validateToken(token);
            return claims.getUsername();
        } catch (Exception e) {
            throw new BusinessException("Invalid or expired token");
        }
    }
    // Custom claims class for easier access to token information
    public static class Claims {
        private Integer userId;
        private String username;
        private String role;

        public Integer getUserId() { return userId; }
        public void setUserId(Integer userId) { this.userId = userId; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}
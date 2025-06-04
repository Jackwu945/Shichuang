package com.cherrysigma.practise.util;

import com.cherrysigma.practise.exception.BusinessException;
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
    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS512);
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
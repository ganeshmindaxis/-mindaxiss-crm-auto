package com.bizauto360.auth;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bizauto360.user.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration:900000}")
    private long jwtExpiration;

    @Value("${app.jwt.refresh-expiration:604800000}")
    private long jwtRefreshExpiration;

    // Convert Base64 secret into a cryptographic signing key
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate JWT access token
    public String generateToken(User user) {
        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + jwtExpiration);

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("tenantId", user.getTenant().getId())
                .claim("role", user.getRole().name())
                .claim("type", "ACCESS")
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    // Generate JWT refresh token
    public String generateRefreshToken(User user) {
        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + jwtRefreshExpiration);

        return Jwts.builder()
                .id(java.util.UUID.randomUUID().toString())
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("tenantId", user.getTenant().getId())
                .claim("type", "REFRESH")
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    // Extract all claims from token
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extract email from token
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract tenant ID from token
    public Long extractTenantId(String token) {
        Object tenantClaim = extractAllClaims(token).get("tenantId");
        if (tenantClaim instanceof Number) {
            return ((Number) tenantClaim).longValue();
        }
        return null;
    }

    // Validate token against the authenticated user
    public boolean isTokenValid(String token, User user) {
        Claims claims = extractAllClaims(token);
        String username = claims.getSubject();
        return username.equals(user.getEmail()) && claims.getExpiration().after(new Date());
    }

    public long getExpiration() {
        return jwtExpiration;
    }
}

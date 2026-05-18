package com.example.ahmad1234.security;

import io.jsonwebtoken.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private int jwtExpiration;

    private final Map<String, Long> invalidatedTokens = new ConcurrentHashMap<>();

    public String generateToken(Long userId, String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("username", username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    public Long validateTokenAndGetUserId(String token) {
        try {
            if (invalidatedTokens.containsKey(token)) {
                log.warn("Token is blacklisted");
                return null;
            }

            Claims claims = Jwts.parser()
                    .setSigningKey(jwtSecret)
                    .parseClaimsJws(token)
                    .getBody();

            return Long.parseLong(claims.getSubject());
        } catch (ExpiredJwtException e) {
            log.warn("Token expired");
        } catch (SignatureException e) {
            log.warn("Invalid token signature");
        } catch (MalformedJwtException e) {
            log.warn("Malformed token");
        } catch (Exception e) {
            log.warn("Token validation failed: {}", e.getMessage());
        }
        return null;
    }

    public void invalidateToken(String token) {
        invalidatedTokens.put(token, System.currentTimeMillis());
        log.info("Token invalidated");
    }
}
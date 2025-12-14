package com.hungjava.infrastructure.jwt.impl;

import com.hungjava.common.constants.TokenType;
import com.hungjava.common.exception.JwtExpiredException;
import com.hungjava.common.exception.JwtInvalidException;
import com.hungjava.infrastructure.jwt.JwtService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
@Slf4j(topic = "JWT SERVICE")
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {
    @Value("${jwt.accessSecretKey}")
    private String accessSecretKey;
    @Value("${jwt.refreshSecretKey}")
    private String refreshSecretKey;
    @Value("${jwt.access-expiration-ms}")
    private long accessExpirationMinutes;
    @Value("${jwt.refresh-expiration-ms}")
    private long refreshExpirationMinutes;


    // generate access token
    @Override
    public String generateAccessToken(String username, List<String> authorities) {
        log.info("Generating access token for user: {} , with roles: {}", username, authorities);
        return buildToken(username, authorities, TokenType.ACCESS_TOKEN, Duration.ofMinutes(accessExpirationMinutes));
    }

    // generate refresh token
    @Override
    public String generateRefreshToken(String username, List<String> authorities) {
        log.info("Generating refresh token for user: {}, with roles: {}", username, authorities);
        return buildToken(username, authorities, TokenType.REFRESH_TOKEN, Duration.ofDays(refreshExpirationMinutes));
    }

    // extract username from token
    @Override
    public String extractUsername(String accessToken, TokenType tokenType) {
        Claims claims = extractAllClaims(accessToken, tokenType);
        return claims.getSubject();
    }

    private <T> T extractClaims(String token, TokenType tokenType, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token, tokenType);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token, TokenType tokenType) {
        if (token == null || token.isEmpty()) {
            throw new JwtInvalidException("Token is null or empty");
        }

        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getKey(tokenType))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }catch (ExpiredJwtException e) {
            throw new JwtExpiredException("Token expired: " + e.getMessage(), e);
        }catch (JwtException | IllegalArgumentException e) {
            throw new JwtInvalidException("Invalid token: " + e.getMessage(), e);
        }
    }


    private String buildToken(String username, List<String> authorities, TokenType tokenType, Duration expiration) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", authorities);

        Instant now = Instant.now();
        Instant expiresAt = now.plus(expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiresAt))
                .signWith(getKey(tokenType), SignatureAlgorithm.HS256)
                .compact();
    }


    private Key getKey(TokenType tokenType) {
        String secretKey = switch (tokenType) {
            case ACCESS_TOKEN -> accessSecretKey;
            case REFRESH_TOKEN -> refreshSecretKey;
        };

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        if (keyBytes.length < 32) { // HS256 requires at least 256-bit key
            throw new IllegalArgumentException("JWT secret key is too short, must be at least 32 bytes");
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }


    @Override
    public boolean isTokenValid(String token, TokenType tokenType, UserDetails userDetails) {
        final String username = extractUsername(token, tokenType);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token, tokenType));
    }

    @Override
    public boolean isTokenExpired(String token, TokenType tokenType) {
        return extractExpiration(token, tokenType).before(new Date());
    }

    @Override
    public Date extractExpiration(String token, TokenType tokenType) {
        return extractAllClaims(token, tokenType).getExpiration();
    }
















}

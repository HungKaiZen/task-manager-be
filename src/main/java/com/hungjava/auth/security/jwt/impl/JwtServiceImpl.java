package com.hungjava.auth.security.jwt.impl;

import com.hungjava.auth.domain.enums.ExpirationType;
import com.hungjava.auth.domain.enums.TokenType;
import com.hungjava.auth.presentation.dto.RefreshTokenResult;
import com.hungjava.auth.presentation.dto.TokenTime;
import com.hungjava.auth.util.ExpirationTimeProvider;
import com.hungjava.common.exception.JwtExpiredException;
import com.hungjava.common.exception.JwtInvalidException;
import com.hungjava.auth.security.jwt.JwtService;
import com.hungjava.config.properties.JwtProperties;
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
import java.util.*;
import java.util.function.Function;

@Service
@Slf4j(topic = "JWT SERVICE")
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtProperties jwtProperties;
    private final ExpirationTimeProvider expirationTimeProvider;



    // generate access token
    @Override
    public String generateAccessToken(String username, List<String> authorities) {
        log.info("Generating access token for user: {} , with roles: {}", username, authorities);
        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.ACCESS_TOKEN);
        return buildToken(
                username,
                authorities,
                TokenType.ACCESS_TOKEN,
                tokenTime,
                null
        );
    }

    @Override
    public RefreshTokenResult generateRefreshToken(String username) {
        log.info("Generating refresh token for user: {}", username);

        String jti = UUID.randomUUID().toString();

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.REFRESH_TOKEN);

        String token = buildToken(
                username,
                null,
                TokenType.REFRESH_TOKEN,
                tokenTime,
                jti
        );
        return new RefreshTokenResult(token, jti, tokenTime.expiresAt());
    }


    // extract username from token
    @Override
    public String extractUsername(String accessToken, TokenType tokenType) {
        Claims claims = extractAllClaims(accessToken, tokenType);
        return claims.getSubject();
    }


    @Override
    public Claims extractAllClaims(String token, TokenType tokenType) {
        if (token == null || token.isEmpty()) {
            throw new JwtInvalidException("Token is null or empty");
        }

        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getKey(tokenType))
                    .setAllowedClockSkewSeconds(30) // clock skew
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }catch (ExpiredJwtException e) {
            throw new JwtExpiredException("Token expired: " + e.getMessage(), e);
        }catch (JwtException | IllegalArgumentException e) {
            throw new JwtInvalidException("Invalid token: " + e.getMessage(), e);
        }
    }


    private String buildToken(
            String username,
            List<String> authorities,
            TokenType tokenType,
            TokenTime tokenTime,
            String jti
    ) {
        Map<String, Object> claims = new HashMap<>();

        if (authorities != null) {
            claims.put("roles", authorities);
        }


        JwtBuilder builder = Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuer(jwtProperties.getExpectedIssuer())
                .setAudience("web-client")
                .setIssuedAt(Date.from(tokenTime.issuedAt()))
                .setExpiration(Date.from(tokenTime.expiresAt()))
                .signWith(getKey(tokenType), SignatureAlgorithm.HS256);

        if (jti != null) {
            builder.setId(jti);
        }

        return builder.compact();
    }


    private Key getKey(TokenType tokenType) {
        String secretKey = switch (tokenType) {
            case ACCESS_TOKEN -> jwtProperties.getAccessSecretKey();
            case REFRESH_TOKEN -> jwtProperties.getRefreshSecretKey();
        };

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        if (keyBytes.length < 32) { // HS256 requires at least 256-bit key
            throw new IllegalArgumentException("JWT secret key is too short, must be at least 32 bytes");
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }



}

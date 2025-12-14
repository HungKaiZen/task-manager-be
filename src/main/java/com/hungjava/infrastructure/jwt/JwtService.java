package com.hungjava.infrastructure.jwt;

import com.hungjava.common.constants.TokenType;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.List;

public interface JwtService {

    String generateAccessToken(String username, List<String> authorities);
    String generateRefreshToken(String username, List<String> authorities);
    String extractUsername(String accessToken, TokenType tokenType);
    boolean isTokenValid(String accessToken, TokenType tokenType, UserDetails userDetails);
    boolean isTokenExpired(String accessToken, TokenType tokenType);
    Date extractExpiration(String accessToken, TokenType tokenType);

}

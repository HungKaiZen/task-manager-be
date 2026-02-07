package com.hungjava.auth.security.jwt;

import com.hungjava.auth.domain.enums.TokenType;
import com.hungjava.auth.presentation.dto.RefreshTokenResult;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Date;
import java.util.List;

public interface JwtService {

    String generateAccessToken(String username, List<String> authorities);
    RefreshTokenResult generateRefreshToken(String username);
    String extractUsername(String accessToken, TokenType tokenType);
    Claims extractAllClaims(String token, TokenType tokenType);

}

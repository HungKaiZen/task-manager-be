package com.hungjava.config;

import com.hungjava.auth.domain.enums.TokenType;
import com.hungjava.auth.security.jwt.JwtService;
import com.hungjava.common.exception.JwtInvalidException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "JWT AUTHENTICATION FILTER")
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Value("${jwt.expected-issuer}")
    private String expectedIssuer;

    private static final String AUTHENTICATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();



    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        log.info("Jwt authentication filter");

        try {

            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = extractAccessToken(request);

            if (token == null) {
                filterChain.doFilter(request, response);
                return;
            }

            // Parse & validate access token (signature + exp)
            Claims claims = jwtService.extractAllClaims(token, TokenType.ACCESS_TOKEN);

            // Validate issuer
            if (!expectedIssuer.equals(claims.getIssuer())) {
                throw new JwtInvalidException("Invalid token issuer");
            }

            final String username = claims.getSubject();
            if (!StringUtils.hasText(username)) {
                throw new JwtInvalidException("Token subject is missing");
            }

            // Load user form db
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Create Authentication
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
            );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.debug("Authenticated user '{}' via JWT", username);

            filterChain.doFilter(request, response);


        } catch (Exception e) {
            log.error("JWT filter error: {}", e.getMessage());
            SecurityContextHolder.clearContext();
            throw e;
        }
    }

    private String extractAccessToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHENTICATION_HEADER);

        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX_LENGTH);
        }
        return null;
    }


}

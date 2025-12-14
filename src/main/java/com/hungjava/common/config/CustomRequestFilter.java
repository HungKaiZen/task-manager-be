package com.hungjava.common.config;

import com.hungjava.common.constants.TokenType;
import com.hungjava.infrastructure.jwt.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "CUSTOM REQUEST FILTER")
public class CustomRequestFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        log.info("Customer Request Filter");


        String path = request.getRequestURI();

        // Nếu là endpoint public, bỏ qua filter
        if (path.startsWith("/auth/login") ||
                path.startsWith("/auth/refresh") ||
                path.startsWith("/auth/verifyDevice")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/user/register") || path.startsWith("/user/verify-email")) {
            filterChain.doFilter(request, response);
            return;
        }



        try {
//            final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            final String authHeader = request.getHeader("Authorization");
            // Không có header hoặc sai format → bỏ qua cho filter tiếp theo
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }
            final String jwtToken = authHeader.substring(7);
            final String username = jwtService.extractUsername(jwtToken, TokenType.ACCESS_TOKEN);
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Lấy user từ DB
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                // Verify token
                boolean isTokenValid = jwtService.isTokenValid(jwtToken, TokenType.ACCESS_TOKEN, userDetails);
                if (isTokenValid) {
                    // Tạo authentication object
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities()
                    );
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // Đăng ký vào SecurityContext để request sau có thể lấy user
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
        }catch (Exception e) {
            log.error("JWT filter error: {}", e.getMessage());
            // Không throw exception — cho phép request đi tiếp (backend sẽ trả 401 khi request handler cần authentication)
        }
        filterChain.doFilter(request, response);
    }
}

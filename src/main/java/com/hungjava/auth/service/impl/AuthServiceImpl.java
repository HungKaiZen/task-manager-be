package com.hungjava.auth.service.impl;

import com.hungjava.auth.service.*;
import com.hungjava.common.util.CookieUtil;
import com.hungjava.common.util.TokenHashUtil;
import com.hungjava.common.util.TokenGeneratorUtil;
import com.hungjava.common.constants.TokenStatus;
import com.hungjava.common.constants.TokenType;
import com.hungjava.common.service.EmailService;
import com.hungjava.common.context.DeviceInfo;
import com.hungjava.auth.dto.LoginRequest;
import com.hungjava.auth.dto.TokenResponse;
import com.hungjava.common.exception.LockedException;
import com.hungjava.common.exception.SessionRevokedException;
import com.hungjava.auth.entity.RefreshTokenEntity;
import com.hungjava.auth.entity.TrustedDeviceEntity;
import com.hungjava.infrastructure.jwt.JwtService;
import com.hungjava.user.entity.model.UserEntity;
import com.hungjava.common.util.LockStatus;
import com.hungjava.common.exception.VerificationException;
import com.hungjava.common.context.RequestContext;
import com.hungjava.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION SERVICE")
public class AuthServiceImpl implements AuthService {
    @Value("${app.frontend-url}")
    private String appUrl;
    private final TokenHashUtil tokenHashUtil;
    private final JwtService jwtService;
    private final UserService userService;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;
    private final TrustedDeviceService trustedDeviceService;
    private final VerificationAttemptService vAttemptService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public TokenResponse getAccessToken(LoginRequest loginRequest, RequestContext ctx, HttpServletResponse response) {
        log.info("get access token");

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

            UserEntity userEntity = userService.getUserByUsername(loginRequest.getUsername());
            if(userEntity != null && vAttemptService.isLocked(userEntity)) {
                long remain = vAttemptService.getRemainingLockSeconds(userEntity);
                throw new LockedException("Account is locked. Try again in " + remain + " seconds", remain);
            }
            UserEntity successFulUser = getUserByUsername(authentication.getName());
            vAttemptService.resetLoginAttempt(successFulUser);
        }catch (BadCredentialsException | DisabledException e) {
            log.warn("Authentication failed for username: {}", loginRequest.getUsername());

            // delay
            try {
                Thread.sleep(ThreadLocalRandom.current().nextInt(100, 200));
            } catch (InterruptedException ignored) {}

            LockStatus lockStatus = vAttemptService.handleFailedLogin(loginRequest.getUsername());
            if (lockStatus.isLocked()) {
                long remain  = lockStatus.remainingSeconds();
                throw new LockedException("Account is locked due to too many failed attempts. Try again in " + remain + " seconds", remain);
            }

            if (e instanceof DisabledException) {
                throw new AccessDeniedException("Account is disabled");
            }
            throw new BadCredentialsException("Incorrect username or password");
        }


        String username = authentication.getName();
        UserEntity user = getUserByUsername(username);

        DeviceInfo device = DeviceInfo.fromContext(ctx);

        log.info("Detected device: {} for user: {} from IP: {}", device.deviceName(), username, device.ipAddress());


        // check if device is trusted
        TrustedDeviceEntity trustedDeviceOpt = trustedDeviceService.getByUserAndDeviceAndTokenStatus(user, device.deviceHash(), TokenStatus.ACTIVE);

        if (trustedDeviceOpt == null) {
            log.info("New device detected for user {}:  {}", username, device.deviceHash());

            // Generate verification code
            String verificationCode = TokenGeneratorUtil.generateVerificationCode();
            Instant expireAt = Instant.now().plus(15, ChronoUnit.MINUTES);

            TrustedDeviceEntity newDevice = new TrustedDeviceEntity(
                    device.deviceHash(),
                    device.ipAddress(),
                    device.contextHash(),
                    TokenStatus.INACTIVE,
                    tokenHashUtil.hash(verificationCode),
                    expireAt,
                    false,
                    0,
                    null,
                    null,
                    null,
                    user
            );
            trustedDeviceService.saveTrustedDevice(newDevice);

            // Send verification email
            emailService.sendVerifyNewDevice(user.getEmail(), device.deviceName(), device.ipAddress(), device.zone(), Instant.now(), verificationCode);

            return TokenResponse.builder()
                    .status("DEVICE_VERIFICATION_REQUIRED")
                    .message("Please verify your new device via email")
                    .build();
        }

        // Device verified -> proceed with JWT
        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        String accessToken = jwtService.generateAccessToken(username, authorities);
        String refreshToken = jwtService.generateRefreshToken(username, authorities);
        Instant refreshTokenExpiry = Instant.now().plus(14, ChronoUnit.DAYS);

        // Revoke old refresh tokens for this device
        refreshTokenService.revokeOldToken(user, device.deviceHash());

        // save new refresh token
        refreshTokenService.createRefreshToken(user, device.deviceHash(), refreshToken, refreshTokenExpiry, device.ipAddress());

        // Add refresh token to HttpOnly cookie
        CookieUtil.addRefreshTokenToCookie(refreshToken, response);

        // Send alert email if this is first verified login from this device
        if (!trustedDeviceOpt.isAlertSent() && trustedDeviceOpt.getTokenStatus() == TokenStatus.ACTIVE) {
            emailService.sendDeviceAlert(
                    user.getEmail(),
                    device.deviceName(),
                    device.ipAddress(),
                    device.zone(),
                    Instant.now(),
                    appUrl
            );
            trustedDeviceOpt.setAlertSent(true);
            trustedDeviceService.saveTrustedDevice(trustedDeviceOpt);
        }

        log.info("Uer {} logged in successfully from device {}", username, device.deviceHash());

        return TokenResponse.builder()
                .accessToken(accessToken)
                .build();
    }

    @Override
    @Transactional
    public TokenResponse refreshAccessToken(RequestContext ctx, HttpServletRequest request, HttpServletResponse response) {
        log.info("refresh access token");

        String refreshToken = CookieUtil.getRefreshTokenFromCookie(request);
        if (refreshToken == null) {
            log.warn("Refresh token is null");
            throw new BadCredentialsException("No refresh token found - already logged out");
        }

        // ✅ Detect device
        String deviceName = ctx.getDeviceName();              // Windows - Chrome
        String deviceHash = ctx.getDeviceHash(); // fingerprint
        String contextHash = ctx.getContextHash(); // suspicious context
        String ipAddress = ctx.getIpAddress();                // IP thật

        try {
            String username = jwtService.extractUsername(refreshToken, TokenType.REFRESH_TOKEN);
            UserEntity user = getUserByUsername(username);

            // check hash refresh token in db
            boolean validRefreshToken = refreshTokenService.validateRefreshToken(user, deviceHash, refreshToken);
//            if (!validRefreshToken) {
//                throw new BadCredentialsException("Invalid refresh token. Please try login again");
//            }
            if (!validRefreshToken) {
                throw new SessionRevokedException("SESSION_REVOKED");
            }

            // revoke old refresh token
            refreshTokenService.revokeOldToken(user, deviceHash);

            List<String> authorities = user.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            String newAccessToken = jwtService.generateAccessToken(username, authorities);
            String newRefreshToken = jwtService.generateRefreshToken(username, authorities);

            Instant expiresAt = Instant.now().plus(14, ChronoUnit.DAYS);
            refreshTokenService.createRefreshToken(user, deviceHash, newRefreshToken, expiresAt, ipAddress);

            CookieUtil.addRefreshTokenToCookie(newRefreshToken, response);

            return TokenResponse.builder()
                    .accessToken(newAccessToken)
                    .build();
        }catch (Exception e) {
            log.error("Failed to refresh access token: {}", e.getMessage());
            throw new BadCredentialsException("Failed to refresh access token");
        }
    }


    @Override
    @Transactional
    public String logout(RequestContext ctx, HttpServletRequest request, HttpServletResponse response) {
        log.info("logout request");
//         get refresh token from cookie
        String rawRefreshToken = CookieUtil.getRefreshTokenFromCookie(request);
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            log.warn("No refresh token in cookie");
            CookieUtil.removeRefreshTokenFromCookie(response);
            return "No refresh token found - already logged out";
        }

        try {
            String username = jwtService.extractUsername(rawRefreshToken, TokenType.REFRESH_TOKEN);
            UserEntity user = getUserByUsername(username);
            String deviceHash = ctx.getDeviceHash();
            refreshTokenService.revokeOldToken(user, deviceHash);

            CookieUtil.removeRefreshTokenFromCookie(response);
            log.info("Logged out successfully from device {}", username);
            return "Logged out successfully";
        } catch (Exception e) {
            log.error("Logout failed with invalid token", e);
            CookieUtil.removeRefreshTokenFromCookie(response);
            return "Invalid refresh token - cookie cleared";
        }

    }

    @Override
    @Transactional
    public String logoutAllDevices(RequestContext ctx, HttpServletRequest request, HttpServletResponse response) {
        log.info("logout all devices");
        String rawRefreshToken = CookieUtil.getRefreshTokenFromCookie(request);
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            log.warn("No refresh token in cookie");
            throw new BadCredentialsException("No refresh token found - already logged out");
        }
        String username = jwtService.extractUsername(rawRefreshToken, TokenType.REFRESH_TOKEN);
        UserEntity user = getUserByUsername(username);

        List<RefreshTokenEntity> tokens = refreshTokenService.getRefreshTokenEntities(user);
        tokens.forEach(token -> {
            refreshTokenService.revokeOldToken(user);

        });
        CookieUtil.removeRefreshTokenFromCookie(response);
        return "Logged out successfully";
    }


    @Override
    @Transactional
    public String verifyDevice(RequestContext ctx, String code, HttpServletRequest request) {
        log.info("Verifying device code: {}", code);
        String deviceHash = ctx.getDeviceHash();
        log.info("Verifying device code: {} with device {}", code, deviceHash);

        // Find the TOP-most recent trusted device for this hash, regardless of its status initially
        // This is crucial for applying rate limiting/locking even if the token is revoked/expired
        TrustedDeviceEntity trustedDevice = trustedDeviceService
                .getTopByDeviceHashOrderByExpireAtDesc(deviceHash);


        // --- Rate Limiting/Locking Check (MUST come early) ---
        // is locked
        if (trustedDevice.getLockedUntil() != null && trustedDevice.getLockedUntil().isAfter(Instant.now())) {
            long remain = ChronoUnit.SECONDS.between(Instant.now(), trustedDevice.getLockedUntil());
            throw new LockedException("Too many invalid attempts. Please try again in " + remain + " seconds", remain);
        }
        // --- End Rate Limiting Check ---

        // --- Status Checks (These throw an error but DO NOT trigger the lock logic yet) ---
        // is revoked
        if (trustedDevice.getTokenStatus().equals(TokenStatus.REVOKED)) {
            // Now that the device is found, we should fail the request,
            // but we'll increment the counter *after* checking the code below
            throw new VerificationException("Invalid verification code (Revoked)");
        }

        // is expired (Only checking INACTIVE tokens since ACTIVE tokens don't expire)
        if (trustedDevice.getTokenStatus().equals(TokenStatus.INACTIVE) && trustedDevice.getExpireAt().isBefore(Instant.now())) {
            throw new VerificationException("Verification code expired");
        }

        // Check if the token is already active/used
        if (trustedDevice.getTokenStatus().equals(TokenStatus.ACTIVE)) {
            throw new VerificationException("Verification code already used");
        }

        // Check if the token is NOT the expected INACTIVE status
        if (!trustedDevice.getTokenStatus().equals(TokenStatus.INACTIVE)) {
            throw new VerificationException("Invalid token status");
        }
        // --- End Status Checks ---


        // Delay random (for timing attack mitigation)
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(200, 800));
        } catch (InterruptedException ignored) {}

        // --- CRITICAL STEP: Verification Code Mismatch/Invalid Code ---
        if (!tokenHashUtil.matches(code, trustedDevice.getVerificationCode())) {
            vAttemptService.lockDevice(trustedDevice);
        }
        // --- End Code Mismatch Logic ---

        // --- SUCCESS LOGIC ---
        vAttemptService.activeDevice(trustedDevice);

        // Revoke any *other* inactive tokens for this device/user pair (good practice)
        trustedDeviceService.revokeInactiveTokenByDeviceHash(deviceHash);

        log.info("Device verified: user={}, device={}", trustedDevice.getUser(), trustedDevice.getDeviceHash());

        return "Device verified successfully. You may continue logging in.";
    }


    private UserEntity getUserByUsername(String username) {
        return userService.getUserByUsername(username);
    }



}

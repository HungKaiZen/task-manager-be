package com.hungjava.auth.service.impl;

import com.hungjava.auth.domain.enums.ExpirationType;
import com.hungjava.auth.presentation.dto.*;
import com.hungjava.auth.repository.RefreshTokenRepository;
import com.hungjava.auth.service.*;
import com.hungjava.auth.util.CookieUtil;
import com.hungjava.auth.util.ExpirationTimeProvider;
import com.hungjava.auth.util.TokenHashUtil;
import com.hungjava.auth.util.TokenGeneratorUtil;
import com.hungjava.auth.domain.enums.TokenStatus;
import com.hungjava.auth.domain.enums.TokenType;
import com.hungjava.common.exception.*;
import com.hungjava.mail.EmailService;
import com.hungjava.auth.domain.entity.RefreshTokenEntity;
import com.hungjava.auth.domain.entity.TrustedDeviceEntity;
import com.hungjava.auth.security.jwt.JwtService;
import com.hungjava.user.domain.entity.Role;
import com.hungjava.user.domain.entity.UserEntity;
import com.hungjava.user.domain.entity.UserHasRole;
import com.hungjava.user.domain.enums.UserStatus;
import com.hungjava.user.service.UserService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final TokenHashUtil tokenHashUtil;
    private final ExpirationTimeProvider expirationTimeProvider;


    private final JwtService jwtService;
    private final UserService userService;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;
    private final TrustedDeviceService trustedDeviceService;
    private final VerificationAttemptService vAttemptService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public TokenResponse authenticateAndIssueTokens(LoginRequest loginRequest, DeviceInfo deviceInfo, HttpServletResponse response) {
        log.info("Get access token.");

        UserEntity user = loadAndValidateAccount(loginRequest.getUsername());

        authenticateCredential(loginRequest, user);

        DeviceAuthResult deviceAuthResult = authorizeDevice(user, deviceInfo);

        if (!deviceAuthResult.trusted()) {
            throw new DeviceVerificationRequiredException(
                    "Please verify your new device via email"
            );
        }

        return issueTokens(user, deviceInfo, response);
    }


    @Override
    @Transactional
    public TokenResponse refreshAccessToken(DeviceInfo deviceInfo, HttpServletRequest request, HttpServletResponse response) {
        log.info("refresh access token");

        String refreshToken = CookieUtil.getRefreshTokenFromCookie(request);
        if (refreshToken == null) {
            throw new InvalidTokenException("Refresh token missing");
        }

        Claims claims = jwtService.extractAllClaims(refreshToken, TokenType.REFRESH_TOKEN);

        String jti = claims.getId();
        String username = claims.getSubject();
        UserEntity user = getUserByUsername(username);

        RefreshTokenEntity storedToken = refreshTokenRepository.findByJti(jti)
                .orElseThrow(() -> new InvalidTokenException("Refresh token not recognized"));

        if (storedToken.getTokenStatus() == TokenStatus.REVOKED) {
            log.warn("Refresh token reuse detected for user {}", username);
            refreshTokenService.revokeAllTokenForUser(user);
            throw new ReuseDetectedException("Refresh token reuse detected");
        }


        // revoke old refresh token
        refreshTokenService.revokeTokenForUserAndDevice(user, deviceInfo.deviceHash());

        List<String> authorities = getAuthorities(user);

        String newAccessToken = jwtService.generateAccessToken(username, authorities);

        RefreshTokenResult newRefreshToken = jwtService.generateRefreshToken(username);


        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.REFRESH_TOKEN);

        refreshTokenService.createRefreshToken(user, newRefreshToken.token(), newRefreshToken.jti(), tokenTime.expiresAt(), deviceInfo);

        CookieUtil.addRefreshTokenToCookie(newRefreshToken.token(), response);

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .build();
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
            refreshTokenService.revokeTokenForUserAndDevice(user, deviceHash);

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
            refreshTokenService.revokeAllTokenForUser(user);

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


        if (trustedDevice.isLocked()) {
            long remainMinutes = vAttemptService.remainLockedMinutes(trustedDevice.getLockedUntil());
            throw new LockedException("Too many invalid attempts. Please try again in " + remainMinutes + " minutes", remainMinutes);
        }
        // --- End Rate Limiting Check ---


        // Delay random (for timing attack mitigation)
        fakeDelay();

        // --- CRITICAL STEP: Verification Code Mismatch/Invalid Code ---
        if (!tokenHashUtil.matches(code, trustedDevice.getVerificationCode())) {
            vAttemptService.increaseAttemptAndLock(trustedDevice);
            throw new VerificationException("Verification code in correct");
        }
        // --- End Code Mismatch Logic ---


        // --- Status Checks (These throw an error but DO NOT trigger the lock logic yet) ---
        // is revoked
        if (trustedDevice.getTokenStatus().equals(TokenStatus.REVOKED)) {
            // Now that the device is found, we should fail the request,
            // but we'll increment the counter *after* checking the code below
            throw new VerificationException("Invalid verification code (Revoked)");
        }

        // is expired (Only checking INACTIVE tokens since ACTIVE tokens don't expire)
        if (trustedDevice.getTokenStatus().equals(TokenStatus.INACTIVE) && trustedDevice.isExpired()) {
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


        // --- SUCCESS LOGIC ---
        trustedDeviceService.activeDevice(trustedDevice);

        // Revoke any *other* inactive tokens for this device/user pair (good practice)
        trustedDeviceService.revokeInactiveTokenByDeviceHash(deviceHash);

        log.info("Device verified: user={}, device={}", trustedDevice.getUser(), trustedDevice.getDeviceHash());

        return "Device verified successfully. You may continue logging in.";
    }


    //================================== Helper method =========================================//


    private UserEntity getUserByUsername(String username) {
        return userService.getUserByUsername(username);
    }

    private void fakeDelay() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 200));
        } catch (InterruptedException ignored) {
        }
    }

    private List<String> getAuthorities(UserEntity user) {
        return user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }


    private void authenticateCredential(LoginRequest request, UserEntity user) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            user.resetFailAttempts();

        } catch (BadCredentialsException | DisabledException e) {

            fakeDelay();

            LockStatus lockStatus = vAttemptService.handleFailedLogin(request.getUsername());
            if (lockStatus.isLocked()) {
                throw new LockedException(
                        "Account is locked due to too many failed attempts. Try again in "
                                + lockStatus.remainingMinutes() + " minutes",
                        lockStatus.remainingMinutes());
            }

            if (e instanceof DisabledException) {
                throw new AccessDeniedException("Account is disables");
            }

            throw new BadCredentialsException("Incorrect username or password");
        }
    }


    private UserEntity loadAndValidateAccount(String username) {

        // load user for login
        UserEntity user = userService.getUserForLogin(username);
        if (user == null) {
            fakeDelay();

            throw new BadCredentialsException("Incorrect username or password");
        }

        // check lock
        if (user.isLocked()) {
            long remainLockedMinutes = vAttemptService.remainLockedMinutes(user.getLockedUntil());

            throw new LockedException(
                    "Account is locked. Try again in " + remainLockedMinutes + " minutes ", remainLockedMinutes
            );
        }

        // check account status
        if (user.getUserStatus().equals(UserStatus.BANNED)) {
            throw new AccessDeniedException("Account is disables");
        }

        return user;
    }

    private DeviceAuthResult authorizeDevice(UserEntity user, DeviceInfo deviceInfo) {
        TrustedDeviceEntity trustedDevice = trustedDeviceService.getActiveDevice(user, deviceInfo.deviceHash());

        if (trustedDevice != null) {
            return DeviceAuthResult.trustedDevice();
        }


        log.info("New device detected for user {}: {}", user.getUsername(), deviceInfo.deviceHash());

        String rawCode = TokenGeneratorUtil.generateVerificationCode();
        String hashedCode = tokenHashUtil.hash(rawCode);

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.DEVICE_VERIFICATION);


        TrustedDeviceEntity newDevice = TrustedDeviceEntity.newInactiveDevice(user, deviceInfo, hashedCode, tokenTime.expiresAt());
        trustedDeviceService.save(newDevice);

        // send verification email
        emailService.sendVerifyNewDevice(user.getEmail(), deviceInfo, tokenTime.issuedAt(), rawCode);


        return DeviceAuthResult.verificationRequired();
    }

    private TokenResponse issueTokens(UserEntity user, DeviceInfo deviceInfo, HttpServletResponse response) {

        List<String> authorities = getAuthorities(user);

        String accessToken = jwtService.generateAccessToken(user.getUsername(), authorities);

        RefreshTokenResult refreshToken = jwtService.generateRefreshToken(user.getUsername());

        TokenTime tokenTime = expirationTimeProvider.nowPlus(ExpirationType.REFRESH_TOKEN);

        // Revoke old refresh token for this device
        refreshTokenService.revokeTokenForUserAndDevice(user, deviceInfo.deviceHash());

        // save NEW refresh token JTI

        refreshTokenService.createRefreshToken(user, refreshToken.token(), refreshToken.jti(), tokenTime.expiresAt(), deviceInfo);

        // Add refresh token to HttpOnly cookie
        CookieUtil.addRefreshTokenToCookie(refreshToken.token(), response);

        // Send alert email if this is first verified login form this device
        trustedDeviceService.markAlertSentIfNeeded(user, deviceInfo);

        log.info("User {} logged in from device {}",
                user.getUsername(),
                deviceInfo.deviceHash());


        return TokenResponse.builder()
                .accessToken(accessToken)
                .build();
    }


}

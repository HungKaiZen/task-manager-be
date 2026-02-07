package com.hungjava.auth.presentation.controller;

import com.hungjava.auth.presentation.dto.DeviceInfo;
import com.hungjava.auth.presentation.dto.LoginRequest;
import com.hungjava.auth.presentation.dto.TokenResponse;
import com.hungjava.common.dto.ApiResponse;
import com.hungjava.auth.service.AuthService;
import com.hungjava.auth.presentation.dto.RequestContext;
import com.hungjava.auth.service.EmailVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.ResponseEntity.accepted;

@RestController
@RequestMapping("/auth")
@Validated
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION CONTROLLER")
public class AuthController {
    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;


    /**
     * LOGIN — tạo AccessToken + HttpOnly RefreshToken cookie
     */
    @Operation(summary = "Login", description = "API login return access token")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response)  {
        log.info("Login request: {}", loginRequest);
        RequestContext ctx = RequestContext.from(request);
        DeviceInfo deviceInfo = DeviceInfo.fromContext(ctx);

        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Login successfully.",
                        authService.authenticateAndIssueTokens(loginRequest, deviceInfo, response))
        );
    }

    /**
     * REFRESH — nhận RefreshToken từ Cookie → tạo Access Token mới
     */
    @Operation(summary = "Refresh access token", description = "API refresh access token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refreshAccessToken(HttpServletRequest request, HttpServletResponse response) {
        log.info("Refresh access token");

        RequestContext ctx = RequestContext.from(request);
        DeviceInfo deviceInfo = DeviceInfo.fromContext(ctx);
        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Refresh access token successfully",
                        authService.refreshAccessToken(deviceInfo, request, response))
        );
    }

    /**
     * LOGOUT — xoá cookie refresh token (HttpOnly)
     */
    @Operation(summary = "Logout", description = "API logout delete refresh token from cookie")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request, HttpServletResponse response) {
        log.info("Logout request");
        RequestContext ctx = RequestContext.from(request);

        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Logout successfully",
                        authService.logout(ctx, request, response))
        );
    }

    /**
     * LOGOUT ALL DEVICE— xoá cookie refresh token (HttpOnly)
     */
    @Operation(summary = "Logout all device", description = "API logout all device delete refresh token from cookie")
    @PostMapping("/logout-all")
    public ResponseEntity<ApiResponse<String>> logoutAll(HttpServletRequest request, HttpServletResponse response) {
        log.info("Logout all device");
        RequestContext ctx = RequestContext.from(request);

        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Logout all device successfully",
                        authService.logoutAllDevices(ctx, request, response))
        );
    }

    /**
     * VERIFY DEVICE
     */
    @Operation(summary = "Verify device", description = "API verify device by verification code")
    @PostMapping("/verify-device")
    public ResponseEntity<ApiResponse<String>> verifyDevice(@Valid @RequestBody String verificationCode, HttpServletRequest request) {
        log.info("Verify device request");
        RequestContext ctx = RequestContext.from(request);
        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.OK.value(),
                        "Verify successfully",
                        authService.verifyDevice(ctx, verificationCode, request))
        );
    }

    @Operation(summary = "Verification email", description = "API verification email")
    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<String>> verifyEmail(@Valid @RequestBody String verificationToken, HttpServletRequest request)  {
        log.info("Verify email request: {}", verificationToken);
        RequestContext ctx = RequestContext.from(request);
        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.ACCEPTED.value(),
                        "Success",
                        emailVerificationService.verifyToken(verificationToken, ctx))
        );
    }


    @Operation(summary = "Send verification email", description = "API send verification email")
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<String>> resendVerification(@Valid @RequestBody String email)  {
        log.info("Resend verification email request: {}", email);
        emailVerificationService.resendVerificationByEmail(email);

        return ResponseEntity.accepted().body(
                new ApiResponse<>(
                        HttpStatus.ACCEPTED.value(),
                        "Success",
                       "")
        );
    }



}

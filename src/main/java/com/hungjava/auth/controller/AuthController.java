package com.hungjava.auth.controller;

import com.hungjava.auth.dto.LoginRequest;
import com.hungjava.common.dto.ApiResponse;
import com.hungjava.auth.service.AuthService;
import com.hungjava.common.context.RequestContext;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION CONTROLLER")
public class AuthController {
    private final AuthService authService;

    /**
     * LOGIN — tạo AccessToken + HttpOnly RefreshToken cookie
     */
    @Operation(summary = "Login", description = "API login return access token")
    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response) {
        log.info("Login request: {}", loginRequest);
        RequestContext ctx = RequestContext.from(request);
        return new ApiResponse<>(HttpStatus.OK.value(), "Login successfully", authService.getAccessToken(loginRequest, ctx, response));
    }

    /**
     * REFRESH — nhận RefreshToken từ Cookie → tạo Access Token mới
     */
    @Operation(summary = "Refresh access token", description = "API refresh access token")
    @PostMapping("/refresh")
    public ApiResponse<?> refreshAccessToken(HttpServletRequest request, HttpServletResponse response) {
        log.info("Refresh access token");
        RequestContext ctx = RequestContext.from(request);
        return new ApiResponse<>(HttpStatus.OK.value(), "Refresh access token successfully", authService.refreshAccessToken(ctx, request, response));
    }

    /**
     * LOGOUT — xoá cookie refresh token (HttpOnly)
     */
    @Operation(summary = "Logout", description = "API logout delete refresh token from cookie")
    @PostMapping("/logout")
    public ApiResponse<?> logout(HttpServletRequest request, HttpServletResponse response) {
        log.info("Logout request");
        RequestContext ctx = RequestContext.from(request);
        return new ApiResponse<>(HttpStatus.OK.value(), "Logout successfully", authService.logout(ctx, request, response));
    }

    /**
     * LOGOUT ALL DEVICE— xoá cookie refresh token (HttpOnly)
     */
    @Operation(summary = "Logout all device", description = "API logout all device delete refresh token from cookie")
    @PostMapping("/logout-all")
    public ApiResponse<?> logoutAll(HttpServletRequest request, HttpServletResponse response) {
        log.info("Logout all device");
        RequestContext ctx = RequestContext.from(request);
        return new ApiResponse<>(HttpStatus.OK.value(), "Logout all device successfully", authService.logoutAllDevices(ctx, request, response));
    }

    /**
     * VERIFY DEVICE
     */
    @Operation(summary = "Verify device", description = "API verify device by verification code")
    @PostMapping("/verify-device")
    public ApiResponse<?> verifyDevice(@RequestBody String verificationCode, HttpServletRequest request) {
        log.info("Verify device request");
        RequestContext ctx = RequestContext.from(request);
        return new ApiResponse<>(HttpStatus.OK.value(), "Verify successfully", authService.verifyDevice(ctx, verificationCode, request));
    }



}

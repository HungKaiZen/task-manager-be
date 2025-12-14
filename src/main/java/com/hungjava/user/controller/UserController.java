package com.hungjava.user.controller;

import com.hungjava.common.context.RequestContext;
import com.hungjava.common.dto.ApiResponse;
import com.hungjava.user.dto.request.UserCreationRequest;
import com.hungjava.user.service.EmailVerificationService;
import com.hungjava.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
@Slf4j(topic = "USER CONTROLLER")
public class UserController {
    private final UserService userService;
    private final EmailVerificationService emailVerificationService;

    @Operation(summary = "Register", description = "API add new user save to database")
    @PostMapping("/register")
    public ApiResponse<?> register(@RequestBody UserCreationRequest userRequest, HttpServletRequest request) {
        log.info("Add user request: {}", userRequest);
        RequestContext ctx = RequestContext.from(request);
        return new ApiResponse<>(HttpStatus.CREATED.value(), "User created successfully", userService.register(userRequest, ctx));
    }

    @Operation(summary = "Verification email", description = "API verification email")
    @PostMapping("/verify")
    public ApiResponse<?> verify(@RequestBody String verificationToken, HttpServletRequest request) {
        log.info("Verify email request: {}", verificationToken);
        RequestContext ctx = RequestContext.from(request);
        return new ApiResponse<>(HttpStatus.ACCEPTED.value(), "Success", emailVerificationService.verifyToken(verificationToken, ctx));
    }


    @Operation(summary = "Send verification email", description = "API send verification email")
    @PostMapping("/resend-verification")
    public ApiResponse<?> resendVerification(@RequestBody String email) {
        log.info("Resend verification email request: {}", email);
        emailVerificationService.resendVerificationByEmail(email);
        return new ApiResponse<>(HttpStatus.ACCEPTED.value(), "Success", "");
    }

}
